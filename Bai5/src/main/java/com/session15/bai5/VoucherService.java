package com.session15.bai5;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private VoucherUsageRepository voucherUsageRepository;

    @Transactional
    public void applyVoucher(Long userId, String code) {

        Voucher voucher = voucherRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Mã giảm giá không tồn tại!"));

        if (!"ACTIVE".equals(voucher.getStatus())) {
            throw new IllegalArgumentException("Mã giảm giá đã bị vô hiệu hóa!");
        }
        if (voucher.getExpiredAt() != null && voucher.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã giảm giá đã hết hạn!");
        }

        if (voucher.getQuantity() <= 0) {
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng!");
        }

        if (voucherUsageRepository.existsByUserIdAndVoucherId(userId, voucher.getId())) {
            throw new IllegalArgumentException("Bạn đã sử dụng mã này rồi!");
        }

        voucher.setQuantity(voucher.getQuantity() - 1);
        voucherRepository.save(voucher);

        VoucherUsage usage = new VoucherUsage();
        usage.setUserId(userId);
        usage.setVoucherId(voucher.getId());
        usage.setUsedAt(LocalDateTime.now());
        voucherUsageRepository.save(usage);
    }
}