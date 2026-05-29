package org.example.campustrade.controller;

import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConstants;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.campustrade.entity.Order;
import org.example.campustrade.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * ClassName: PayController
 *
 * @Author 高宇
 * @Create 2026/5/27 22:05
 * @Version 1.0
 */
@RestController
@RequestMapping("/pay")
public class PayController {

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private OrderService orderService;

    @Value("${alipay.notify-url}")
    private String notifyUrl;

    @Value("${alipay.return-url}")
    private String returnUrl;

    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;

    // 发起支付，返回支付宝支付页面
    @GetMapping("/alipay")
    public void pay(@RequestParam String orderNo, HttpServletResponse response) throws Exception {
        Order order = orderService.getOne(new QueryWrapper<Order>().eq("order_no", orderNo));
        if (order == null || order.getStatus() != 0) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("订单不存在或已支付");
            return;
        }

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(notifyUrl);
        request.setReturnUrl(returnUrl);

        String bizContent = "{" +
                "\"out_trade_no\":\"" + orderNo + "\"," +
                "\"total_amount\":\"" + order.getAmount() + "\"," +
                "\"subject\":\"" + order.getGoodsTitle() + "\"," +
                "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
                "}";

        request.setBizContent(bizContent);

        String form = alipayClient.pageExecute(request).getBody();
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(form);
    }

    // 支付宝异步回调（本地测不了，部署后才能收到）
    @PostMapping("/alipay/notify")
    public String notify(HttpServletRequest request) throws Exception {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = String.join(",", values);
            params.put(name, valueStr);
        }

        boolean signVerified = AlipaySignature.rsaCheckV1(params, alipayPublicKey, AlipayConstants.CHARSET_UTF8, AlipayConstants.SIGN_TYPE_RSA2);
        if (!signVerified) {
            return "fail";
        }

        String orderNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");

        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            Order order = orderService.getOne(new QueryWrapper<Order>().eq("order_no", orderNo));
            if (order != null && order.getStatus() == 0) {
                order.setStatus(1);
                order.setPayTime(LocalDateTime.now());
                orderService.updateById(order);
            }
        }
        return "success";
    }

    // 支付宝同步回调（支付完成后跳转）
    @GetMapping("/alipay/return")
    public String returnUrl(@RequestParam String out_trade_no) {
        return "支付完成，订单号：" + out_trade_no;
    }
}
