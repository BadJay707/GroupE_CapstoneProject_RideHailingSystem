package shared;

public class CardPayment extends Payment{
    private String cardNumber;

    public CardPayment(double amount, String cardNumber) throws InvalidPaymentException{
        super(amount);
        if(cardNumber == null || !cardNumber.trim().matches("^\\d{4} \\d{4} \\d{4} \\d{4}$")){
            throw new InvalidPaymentException("Invalid card number.");
        }
        this.cardNumber = cardNumber.trim();
    }

    //----------------Methods----------------//
    @Override
    public boolean processPayment() throws InvalidPaymentException {
        if(getAmount() <= 0){
            throw new InvalidPaymentException("Invalid cash payment amount.");
        }
        markPaid();
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Card";
    }
}
