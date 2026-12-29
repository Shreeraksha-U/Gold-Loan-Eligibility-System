package com.goldloan.servlet;

import com.goldloan.service.MtmService;
import com.goldloan.util.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;

@WebServlet("/officer/update-rate")
public class RateUpdateServlet extends HttpServlet {

    private final MtmService mtmService = new MtmService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"LOAN_OFFICER".equals(session.getAttribute("role"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int officerId = (int) session.getAttribute("userId");
        String karat = req.getParameter("karat");
        BigDecimal newRate = new BigDecimal(req.getParameter("ratePerGram"));
        BigDecimal ltvCap = new BigDecimal(req.getParameter("ltvCap")); // e.g. 0.75

        String insertRateSql = """
            INSERT INTO gold_rates (karat, rate_per_gram, ltv_cap, updated_by)
            VALUES (?, ?, ?, ?)
            """;

        String activeLoansSql = """
            SELECT loan_id, net_weight_grams, principal_amount
            FROM loan_applications
            WHERE status = 'APPROVED' AND karat = ?
            """;

        String upsertAlertSql = """
            INSERT INTO margin_alerts (
                loan_id, new_rate_per_gram, collateral_value, current_ltv, ltv_cap, shortfall_amount, status
            )
            VALUES (?, ?, ?, ?, ?, ?, 'OPEN')
            """;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement rateStmt = conn.prepareStatement(insertRateSql)) {
                rateStmt.setString(1, karat);
                rateStmt.setBigDecimal(2, newRate);
                rateStmt.setBigDecimal(3, ltvCap);
                rateStmt.setInt(4, officerId);
                rateStmt.executeUpdate();
            }

            try (PreparedStatement loansStmt = conn.prepareStatement(activeLoansSql)) {
                loansStmt.setString(1, karat);
                try (ResultSet rs = loansStmt.executeQuery()) {
                    while (rs.next()) {
                        int loanId = rs.getInt("loan_id");
                        BigDecimal weight = rs.getBigDecimal("net_weight_grams");
                        BigDecimal principal = rs.getBigDecimal("principal_amount");
                       
                    var eval = mtmService.evaluate(weight, newRate, principal, ltvCap);
                        if (eval.breach()) {
                            try (PreparedStatement alertStmt = conn.prepareStatement(upsertAlertSql)) {
                                alertStmt.setInt(1, loanId);
                                alertStmt.setBigDecimal(2, newRate);
                                alertStmt.setBigDecimal(3, eval.collateralValue());
                                alertStmt.setBigDecimal(4, eval.currentLtv());
                                alertStmt.setBigDecimal(5, ltvCap);
                                alertStmt.setBigDecimal(6, eval.shortfallAmount());
                                alertStmt.executeUpdate();
                            }
                        
                        }
                    }
                }
            }

            conn.commit();
            resp.sendRedirect("officer_dashboard.jsp?rateUpdated=1");
        } catch (Exception e) {
            throw new IOException("MTM rate update failed", e);
        }
    }
}
