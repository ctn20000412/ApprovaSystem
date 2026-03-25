package com.company.airsales.service.biz;

import com.company.airsales.dto.receipt.CreateReceiptDTO;

public interface ReceiptService {

    Long createReceipt(CreateReceiptDTO dto, Long currentUserId, String currentUserName);
}
