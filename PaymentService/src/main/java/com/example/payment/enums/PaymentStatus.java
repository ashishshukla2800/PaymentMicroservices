package com.example.payment.enums;

///We could use a String variable, but that allows invalid values such as "COMPLETED", "DONE" or "PENDING123".
///An enum restricts the values to predefined constants.

public enum PaymentStatus {

    INITIATED,
    PROCESSING,
    SUCCESS,
    FAILED

}
/*
Understand this Java concept
PaymentStatus status = PaymentStatus.INITIATED;

Here:
- PaymentStatus is the enum type.
- status is the variable.
- PaymentStatus.INITIATED is one of its predefined constants.
You cannot assign an arbitrary String to this variable.

*/