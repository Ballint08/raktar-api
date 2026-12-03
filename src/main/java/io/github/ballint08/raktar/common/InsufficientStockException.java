package io.github.ballint08.raktar.common;

public class InsufficientStockException extends RuntimeException {

    private final long available;
    private final int requested;

    public InsufficientStockException(String sku, long available, int requested) {
        super("Not enough stock for " + sku + ": available " + available + ", requested " + requested);
        this.available = available;
        this.requested = requested;
    }

    public long getAvailable() { return available; }
    public int getRequested() { return requested; }
}
