package edu.green.mall;

/** Synchronous settlement event. Delivery and merchant posting share one transaction. */
public record SettlementConfirmed(long merchantId,long batchId,long points) { }
