package com.freegrow.playwrightpractice;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

public class StatizDebugTest {

    @Test
    void debugStatizStructure() {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(false));
            Page page = browser.newContext().newPage();

            String url = "https://www.statiz.co.kr/stats/?m=main&m2=batting&m3=default&so=WAR&ob=DESC&year=2010&sy=&ey=&te=&po=&lt=10100&reg=R&pe=&ds=&de=&we=&hr=&ha=&ct=&st=&vp=&bo=&pt=&pp=&ii=&vc=&um=&oo=&rr=&sc=&bc=&ba=&li=&as=&ae=&pl=&gc=&lr=&pr=50&ph=&hs=&us=&na=&ls=&sf1=&sk1=&sv1=&sf2=&sk2=&sv2=";

            System.out.println("페이지 이동 중...");
            page.navigate(url);

            System.out.println("페이지 로드 대기 중...");
            page.waitForTimeout(5000);

            // 스크린샷 저장
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(Paths.get("statiz_screenshot.png"))
                    .setFullPage(true));
            System.out.println("스크린샷 저장됨: statiz_screenshot.png");

            // 페이지 HTML 출력
            String html = page.content();
            System.out.println("\n========== 페이지 HTML (처음 2000자) ==========");
            System.out.println(html.substring(0, Math.min(2000, html.length())));

            // 테이블 관련 요소 찾기
            System.out.println("\n========== 테이블 요소 검색 ==========");

            // table 태그 찾기
            Locator tables = page.locator("table");
            int tableCount = tables.count();
            System.out.println("발견된 table 개수: " + tableCount);

            for (int i = 0; i < tableCount; i++) {
                Locator table = tables.nth(i);
                String tableId = table.getAttribute("id");
                String tableClass = table.getAttribute("class");
                System.out.println("Table " + i + " - id: " + tableId + ", class: " + tableClass);
            }

            // tbody tr 찾기
            if (tableCount > 0) {
                Locator firstTable = tables.first();

                // 테이블 HTML 출력
                String tableHtml = firstTable.innerHTML();
                System.out.println("\n========== 테이블 HTML (처음 5000자) ==========");
                System.out.println(tableHtml.substring(0, Math.min(5000, tableHtml.length())));

                Locator rows = firstTable.locator("tbody tr");
                int rowCount = rows.count();
                System.out.println("\n첫 번째 테이블의 행 개수: " + rowCount);

                if (rowCount > 0) {
                    System.out.println("\n첫 3개 행의 HTML:");
                    for (int r = 0; r < Math.min(3, rowCount); r++) {
                        Locator row = rows.nth(r);
                        System.out.println("\n=== Row " + r + " ===");
                        System.out.println(row.innerHTML());

                        // td 확인
                        Locator cells = row.locator("td");
                        int cellCount = cells.count();
                        System.out.println("td 개수: " + cellCount);

                        // th 확인
                        Locator thCells = row.locator("th");
                        int thCount = thCells.count();
                        System.out.println("th 개수: " + thCount);
                    }
                }
            }

            browser.close();
        } catch (Exception e) {
            System.err.println("에러 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }
}