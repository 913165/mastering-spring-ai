package com.floorbank.support.model;

import java.util.List;

public record PaymentBatch(List<TransferRequest> payments) {
}
