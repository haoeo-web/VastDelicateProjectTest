package com.Haoea.Test;

import java.io.*;
import java.util.Scanner;

public class logWriteTest {
    public static void main(String[] args) {

        File file=new File(
                "D:\\java\\idea\\javaIUproject\\SpringBootProject\\src\\main\\File\\text.txt");
        if(file.exists()&&file.isFile()){
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));
                 Scanner sc = new Scanner(System.in)) {
                System.out.println("开始输入内容（输入 'exit' 退出）:");

                while (true) {
                    String line = sc.nextLine();

                    // 添加退出条件
                    if ("exit".equalsIgnoreCase(line)) {
                        System.out.println("退出输入");
                        break;
                    }

                    bw.write(line);
                    bw.newLine();
                    bw.flush(); // 及时刷新缓冲区

                    System.out.println("内容已写入，继续输入（输入 'exit' 退出）:");
                }

            } catch (IOException e) {
                System.out.println("写入异常: " + e.getMessage());
            }


        }
    }
}
