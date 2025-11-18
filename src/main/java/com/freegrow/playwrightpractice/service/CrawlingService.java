package com.freegrow.playwrightpractice.service;

import com.freegrow.playwrightpractice.entity.Batter;
import com.freegrow.playwrightpractice.repository.BatterRepository;
import com.microsoft.playwright.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CrawlingService {

    private final BatterRepository batterRepository;

    public CrawlingService(BatterRepository batterRepository) {
        this.batterRepository = batterRepository;
    }

    public List<Batter> startCrawling() {
        List<Batter> allBatters = new ArrayList<>();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            // 2010년부터 2025년까지 반복
            for (int year = 1991; year <= 2025; year++) {
                System.out.println("크롤링 중: " + year + "년");

                String url = "https://www.statiz.co.kr/stats/?m=main&m2=batting&m3=default&so=WAR&ob=DESC&year=" + year + "&sy=&ey=&te=&po=&lt=10100&reg=R&pe=&ds=&de=&we=&hr=&ha=&ct=&st=&vp=&bo=&pt=&pp=&ii=&vc=&um=&oo=&rr=&sc=&bc=&ba=&li=&as=&ae=&pl=&gc=&lr=&pr=50&ph=&hs=&us=&na=&ls=&sf1=&sk1=&sv1=&sf2=&sk2=&sv2=";
                page.navigate(url);
                page.waitForTimeout(5000);

                // 테이블 로드 대기
                page.waitForSelector("table tbody tr");

                // 모든 선수 행 가져오기 (첫 번째 테이블)
                Locator rows = page.locator("table tbody tr");
                int count = rows.count();
                System.out.println("총 행 개수: " + count);

                // 처음 2줄은 헤더이므로 2부터 시작
                for (int i = 2; i < count; i++) {
                    try {
                        Locator row = rows.nth(i);
                        Locator cells = row.locator("td");

                        // td가 없으면 건너뛰기
                        if (cells.count() == 0) {
                            continue;
                        }

                        Batter batter = new Batter();
                        batter.setYear(year);

                        // 선수 이름 (2번째 td - index 1)
                        String nameText = cells.nth(1).textContent().trim();
                        batter.setName(nameText);

                        // 소속팀 (3번째 td - index 2)
                        String teamText = cells.nth(2).textContent().trim();
                        // 팀 정보에서 텍스트만 추출
                        String[] teamParts = teamText.split("\\s+");
                        if (teamParts.length > 0) {
                            batter.setTeam(teamParts[0]);
                        }

                        // 포지션은 팀 정보 안에 함께 있음 (마지막 부분)
                        if (teamParts.length > 1) {
                            batter.setPosition(teamParts[teamParts.length - 1]);
                        }

                        // 경기수 (5번째 td - index 4)
                        batter.setGames(parseInteger(cells.nth(4).textContent()));

                        // 타석 PA (8번째 td - index 7)
                        batter.setPlateAppearances(parseInteger(cells.nth(7).textContent()));

                        // 타수 AB (10번째 td - index 9)
                        batter.setAtBats(parseInteger(cells.nth(9).textContent()));

                        // 득점 R (11번째 td - index 10)
                        batter.setRuns(parseInteger(cells.nth(10).textContent()));

                        // 안타 H (12번째 td - index 11)
                        batter.setHits(parseInteger(cells.nth(11).textContent()));

                        // 2루타 2B (13번째 td - index 12)
                        batter.setDoubles(parseInteger(cells.nth(12).textContent()));

                        // 3루타 3B (14번째 td - index 13)
                        batter.setTriples(parseInteger(cells.nth(13).textContent()));

                        // 홈런 HR (15번째 td - index 14)
                        batter.setHomeRuns(parseInteger(cells.nth(14).textContent()));

                        // 타점 RBI (17번째 td - index 16)
                        batter.setRbis(parseInteger(cells.nth(16).textContent()));

                        // 도루 SB (18번째 td - index 17)
                        batter.setStolenBases(parseInteger(cells.nth(17).textContent()));

                        // 도루실패 CS (19번째 td - index 18)
                        batter.setCaughtStealing(parseInteger(cells.nth(18).textContent()));

                        // 볼넷 BB (20번째 td - index 19)
                        batter.setWalks(parseInteger(cells.nth(19).textContent()));

                        // 삼진 SO (23번째 td - index 22)
                        batter.setStrikeouts(parseInteger(cells.nth(22).textContent()));

                        // 타율 AVG (27번째 td - index 26)
                        batter.setBattingAverage(parseDouble(cells.nth(26).textContent()));

                        // 출루율 OBP (28번째 td - index 27)
                        batter.setOnBasePercentage(parseDouble(cells.nth(27).textContent()));

                        // 장타율 SLG (29번째 td - index 28)
                        batter.setSluggingPercentage(parseDouble(cells.nth(28).textContent()));

                        // OPS (30번째 td - index 29)
                        batter.setOps(parseDouble(cells.nth(29).textContent()));

                        allBatters.add(batter);
                        System.out.println("파싱 완료: " + nameText);

                    } catch (Exception e) {
                        System.err.println("선수 데이터 파싱 실패 (행 " + i + "): " + e.getMessage());
                    }
                }
            }

            // 모든 데이터 DB에 저장
            batterRepository.saveAll(allBatters);
            System.out.println("총 " + allBatters.size() + "명의 선수 데이터 저장 완료");

            browser.close();
        } catch (Exception e) {
            throw new RuntimeException("크롤링 실패: " + e.getMessage(), e);
        }

        return allBatters;
    }

    private Integer parseInteger(String text) {
        try {
            return Integer.parseInt(text.trim().replaceAll("[^0-9-]", ""));
        } catch (Exception e) {
            return null;
        }
    }

    private Double parseDouble(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public List<Batter> getAllBatters() {
        return batterRepository.findAll();
    }
}