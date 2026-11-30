// Model class: one eligibility grade with its travel expense limit
// (master data, table: Eligibility_Category)
import java.math.BigDecimal;
public class EligibilityCategory {
    private int categoryId;
    private String categoryName;
    private BigDecimal maxExpenseLimit;       // reference for validation rule BR-04
    public EligibilityCategory(String categoryName, BigDecimal maxExpenseLimit) {
        this.categoryName = categoryName;
        this.maxExpenseLimit = maxExpenseLimit;
    }
    public EligibilityCategory(int categoryId, String categoryName, BigDecimal maxExpenseLimit) {
        this(categoryName, maxExpenseLimit);
        this.categoryId = categoryId;
    }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public BigDecimal getMaxExpenseLimit() { return maxExpenseLimit; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setMaxExpenseLimit(BigDecimal maxExpenseLimit) { this.maxExpenseLimit = maxExpenseLimit; }
}