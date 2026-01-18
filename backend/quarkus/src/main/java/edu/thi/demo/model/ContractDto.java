package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import lombok.ToString;

@ToString
public class ContractDto {

    private String borrower;
    private String lender;
    private double interestRate;
    private Integer loan;

    public String getBorrower() { return borrower; }
    public void setBorrower(String borrower) { this.borrower = borrower; }

    public String getLender() { return lender; }
    public void setLender(String lender) { this.lender = lender; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public Integer getLoan() { return loan; }
    public void setLoan(Integer loan) { this.loan = loan; }
}
