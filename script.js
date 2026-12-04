const goldRate = 11,700; // Sample 22K rate per gram
    const lendingPercentage = 0.75; // Demo assumption only

    const form = document.getElementById("loanForm");
    const result = document.getElementById("result");
    const applyBtn = document.getElementById("applyBtn");

    form.addEventListener("submit", function (event) {
      event.preventDefault();

      const purity = Number(document.getElementById("purity").value);
      const weight = Number(document.getElementById("weight").value);
      const requested = Number(document.getElementById("requested").value);

      if (!Number.isFinite(weight) || weight <= 0 ||
          !Number.isFinite(requested) || requested <= 0) {
        alert("Enter valid weight and loan amount.");
        return;
      }

      // Simplified estimate; actual lender valuation rules may differ.
      const goldValue = weight * goldRate * (purity / 22);
      const maxLoan = goldValue * lendingPercentage;

      document.getElementById("estimate").textContent =
        maxLoan.toLocaleString("en-IN", {
          style: "currency", currency: "INR", maximumFractionDigits: 0
        });

      const eligible = requested <= maxLoan;
      document.getElementById("message").textContent = eligible
        ? "Your requested amount is within the illustrative estimate. Final approval requires verification."
        : "Your requested amount exceeds the illustrative estimate. Try a lower amount.";

      applyBtn.classList.toggle("hidden", !eligible);
      result.classList.remove("hidden");
    });

    applyBtn.addEventListener("click", function () {
      alert("Application submission will be connected to the Java backend later.");
    });
