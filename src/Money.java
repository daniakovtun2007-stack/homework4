public final class Money {

    private final long amount;
    private final String currency;

    public Money(long amount, String currency) {

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be empty");
        }

        this.amount = amount;
        this.currency = currency;
    }

    public Money add(Money other) {

        checkCurrency(other);

        return new Money(
                Math.addExact(this.amount, other.amount),
                this.currency
        );
    }

    public Money subtract(Money other) {

        checkCurrency(other);

        return new Money(
                Math.subtractExact(this.amount, other.amount),
                this.currency
        );
    }

    public Money multiply(int factor) {

        return new Money(
                Math.multiplyExact(this.amount, factor),
                this.currency
        );
    }

    private void checkCurrency(Money other) {

        if (other == null) {
            throw new IllegalArgumentException("Money cannot be null");
        }

        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Different currencies");
        }
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    @Override
    public String toString() {

        return String.format(
                "%.2f %s",
                amount / 100.0,
                currency
        );
    }
}