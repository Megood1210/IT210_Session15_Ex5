package com.session15.bai5;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private VoucherService voucherService;

    @PostMapping("/apply-voucher")
    public String applyFlashSaleVoucher(@RequestParam("code") String code, Model model) {
        Long currentUserId = 1L;

        try {
            voucherService.applyVoucher(currentUserId, code);
            model.addAttribute("successMsg", "Áp dụng mã giảm giá thành công");

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMsg", e.getMessage());

        } catch (ObjectOptimisticLockingFailureException e) {
            model.addAttribute("errorMsg", "Hệ thống đang quá tải, mã giảm giá đã bị người khác lấy mất. Vui lòng thử lại!");

        } catch (DataIntegrityViolationException e) {
            model.addAttribute("errorMsg", "Bạn không thể dùng mã này nhiều lần!");

        } catch (Exception e) {
            model.addAttribute("errorMsg", "Có lỗi hệ thống xảy ra, vui lòng thử lại sau.");
        }

        return "cart-view";
    }
}