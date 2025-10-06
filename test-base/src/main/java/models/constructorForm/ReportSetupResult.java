package models.constructorForm;

public class ReportSetupResult {
    private final int reportId;
    private final String reportCode;

    public ReportSetupResult(int reportId, String reportCode) {
        this.reportId = reportId;
        this.reportCode = reportCode;
    }

    public int getReportId() {
        return reportId;
    }

    public String getReportCode() {
        return reportCode;
    }
}