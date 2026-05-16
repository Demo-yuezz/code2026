package com.example.controller;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.example.entity.Recharge;
import com.example.mapper.RechargeMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/alipay")
public class AlipayController {

    @Resource
    private RechargeMapper rechargeMapper;

    @Resource
    private UserMapper userMapper;

    @Value("${alipay.appId}")
    private String appId;

    @Value("${alipay.privateKey}")
    private String privateKey;

    @Value("${alipay.alipayPublicKey}")
    private String alipayPublicKey;

    @Value("${alipay.notifyUrl}")
    private String notifyUrl;

    @Value("${alipay.returnUrl}")
    private String returnUrl;

    @PostMapping("/pay")
    @ResponseBody
    public String pay(@RequestParam BigDecimal money,
                      @RequestParam Integer userId) throws Exception {
        Recharge recharge = new Recharge();
        recharge.setMoney(money);
        recharge.setUserId(userId);
        recharge.setType("支付宝");
        recharge.setTime(java.time.LocalDateTime.now().toString());
        rechargeMapper.insert(recharge);

        String orderNo = "RECH" + recharge.getId();

        AlipayClient alipayClient = new DefaultAlipayClient(
            "https://openapi-sandbox.dl.alipaydev.com/gateway.do",
            appId,
            privateKey,
            "json",
            "UTF-8",
            alipayPublicKey,
            "RSA2"
        );

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(returnUrl);
        request.setNotifyUrl(notifyUrl);

        Map<String, String> bizContent = new HashMap<>();
        bizContent.put("out_trade_no", orderNo);
        bizContent.put("total_amount", money.toString());
        bizContent.put("subject", "账户充值");
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        request.setBizContent(com.alibaba.fastjson.JSON.toJSONString(bizContent));

        try {
            String form = alipayClient.pageExecute(request).getBody();
            form = form.replace("http://openapi-sandbox.dl.alipaydev.com", "https://openapi-sandbox.dl.alipaydev.com");
            form = form.replace("http://openapi.alipay.com", "https://openapi.alipay.com");
            System.out.println("支付宝返回表单: " + form);
            return form;
        } catch (Exception e) {
            e.printStackTrace();
            return "错误: " + e.getMessage();
        }
    }

    @GetMapping("/return")
    public String alipayReturn(HttpServletRequest request) {
        System.out.println("支付宝return回调");
        return "redirect:http://localhost:5173/front/userRecharge";
    }

    @PostMapping("/notify")
    @ResponseBody
    public String notifyHandler(HttpServletRequest request) throws Exception {
        System.out.println("收到支付宝notify回调");
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        System.out.println("notify参数: " + params);

        boolean signVerified = AlipaySignature.rsaCheckV1(params, alipayPublicKey, "UTF-8", "RSA2");
        if (signVerified) {
            String trade_status = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(trade_status) || "TRADE_FINISHED".equals(trade_status)) {
                String out_trade_no = params.get("out_trade_no");
                String idStr = out_trade_no.replace("RECH", "");
                try {
                    Integer rechargeId = Integer.parseInt(idStr);
                    Recharge recharge = rechargeMapper.selectById(rechargeId);
                    if (recharge != null && recharge.getUserId() != null) {
                        var user = userMapper.selectById(recharge.getUserId());
                        if (user != null) {
                            user.setAccount(user.getAccount().add(recharge.getMoney()));
                            userMapper.updateById(user);
                            System.out.println("充值成功，用户: " + recharge.getUserId() + ", 金额: " + recharge.getMoney());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return "success";
        }
        return "fail";
    }
}
