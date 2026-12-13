
package moneylens;

public class DepositProduct {

    private String bankName;
    private String productName;
    private String saveTerm;
    private String baseRate;
    private String maxRate;

    public DepositProduct(String bankName, String productName,
                          String saveTerm, String baseRate, String maxRate) {
        this.bankName = bankName;
        this.productName = productName;
        this.saveTerm = saveTerm;
        this.baseRate = baseRate;
        this.maxRate = maxRate;
    }

    public String getBankName() {
        return bankName;
    }

    public String getProductName() {
        return productName;
    }

    public String getSaveTerm() {
        return saveTerm;
    }

    public String getBaseRate() {
        return baseRate;
    }

    public String getMaxRate() {
        return maxRate;
    }
}
