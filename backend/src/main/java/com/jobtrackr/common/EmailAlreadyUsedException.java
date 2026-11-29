package com.jobtrackr.common;

public class EmailAlreadyUsedException extends RuntimeException {
    public EmailAlreadyUsedException(String email) {
        super("Un compte existe déjà avec l'adresse : " + email);
    }
}
