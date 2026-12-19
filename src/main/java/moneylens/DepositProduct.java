
package moneylens;

public class DepositProduct {

    private String bankName;
    private String productName;
    private String saveTerm;
    private String baseRate;
    private String maxRate;

    // 금융감독원 API 추가 정보
    private String joinMember;
    private String specialCondition;
    private String joinDeny;
    private String etcNote;

    // 기존 생성자 유지
    public DepositProduct(
            String bankName,
            String productName,
            String saveTerm,
            String baseRate,
            String maxRate) {

        this(
                bankName,
                productName,
                saveTerm,
                baseRate,
                maxRate,
                "",
                "",
                "",
                ""
        );
    }

    // 확장 생성자
    public DepositProduct(
            String bankName,
            String productName,
            String saveTerm,
            String baseRate,
            String maxRate,
            String joinMember,
            String specialCondition,
            String joinDeny,
            String etcNote) {

        this.bankName = bankName;
        this.productName = productName;
        this.saveTerm = saveTerm;
        this.baseRate = baseRate;
        this.maxRate = maxRate;
        this.joinMember = joinMember;
        this.specialCondition = specialCondition;
        this.joinDeny = joinDeny;
        this.etcNote = etcNote;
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

    public String getJoinMember() {
        return joinMember;
    }

    public String getSpecialCondition() {
        return specialCondition;
    }

    public String getJoinDeny() {
        return joinDeny;
    }

    public String getEtcNote() {
        return etcNote;
    }
}

