package com.example;

//TIP 要<b>运行</b>代码，请按 <shortcut actionId="Run"/> 或
// 点击装订区域中的 <icon src="AllIcons.Actions.Execute"/> 图标。
public class Main {
    public static void main(String[] args) {
        CaptchaGenerator captchaGenerator = new CaptchaGenerator(100, 50,6);
        String code = captchaGenerator.getCode();
        String base64 = captchaGenerator.getBase64();
        System.out.println(code);
        System.out.println(base64);
    }
}