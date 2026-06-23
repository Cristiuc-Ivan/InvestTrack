package com.github.ivan_cristiuc.investtrack.exceptions;

public class DuplicateTickerException extends RuntimeException {
    public DuplicateTickerException(String ticker) {
        super("Asset with ticker already exists: " + ticker);
    }
}
