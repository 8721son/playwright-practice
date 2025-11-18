package com.freegrow.playwrightpractice.service;

import com.freegrow.playwrightpractice.entity.Pitcher;
import com.freegrow.playwrightpractice.repository.PitcherRepository;
import com.microsoft.playwright.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PitcherCrawlingService {

    private final PitcherRepository pitcherRepository;

    public PitcherCrawlingService(PitcherRepository pitcherRepository) {
        this.pitcherRepository = pitcherRepository;
    }

    public List<Pitcher> startCrawling() {
        List<Pitcher> allPitchers = new ArrayList<>();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true));
            BrowserContext context = browser.newContext();
            Page page = context.newPage();

            // 2010년부터 2025년까지 반복
            for (int year = 1991; year <= 2025; year++) {
                System.out.println("투수 크롤링 중: " + year + "년");

                String url = "https://www.statiz.co.kr/stats/?m=main&m2=pitching&m3=default&so=WAR&ob=DESC&year=" + year + "&sy=&ey=&te=&po=&lt=10100&reg=R&pe=&ds=&de=&we=&hr=&ha=&ct=&st=&vp=&bo=&pt=&pp=&ii=&vc=&um=&oo=&rr=&sc=&bc=&ba=&li=&as=&ae=&pl=&gc=&lr=&pr=50&ph=&hs=&us=&na=&ls=&sf1=&sk1=&sv1=&sf2=&sk2=&sv2=";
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

                        Pitcher pitcher = new Pitcher();
                        pitcher.setYear(year);

                        // 선수 이름 (2번째 td - index 1)
                        String nameText = cells.nth(1).textContent().trim();
                        pitcher.setName(nameText);

                        // 소속팀 (3번째 td - index 2)
                        String teamText = cells.nth(2).textContent().trim();
                        String[] teamParts = teamText.split("\\s+");
                        if (teamParts.length > 0) {
                            pitcher.setTeam(teamParts[0]);
                        }

                        // 경기수 G (4번째 td - index 3)
                        pitcher.setGames(parseInteger(cells.nth(3).textContent()));

                        // 승 W (5번째 td - index 4)
                        pitcher.setWins(parseInteger(cells.nth(4).textContent()));

                        // 패 L (6번째 td - index 5)
                        pitcher.setLosses(parseInteger(cells.nth(5).textContent()));

                        // 세이브 SV (7번째 td - index 6)
                        pitcher.setSaves(parseInteger(cells.nth(6).textContent()));

                        // 홀드 HLD (8번째 td - index 7)
                        pitcher.setHolds(parseInteger(cells.nth(7).textContent()));

                        // 이닝 IP (9번째 td - index 8)
                        pitcher.setInningsPitched(parseDouble(cells.nth(8).textContent()));

                        // 피안타 H (10번째 td - index 9)
                        pitcher.setHits(parseInteger(cells.nth(9).textContent()));

                        // 피홈런 HR (11번째 td - index 10)
                        pitcher.setHomeRuns(parseInteger(cells.nth(10).textContent()));

                        // 볼넷 BB (12번째 td - index 11)
                        pitcher.setWalks(parseInteger(cells.nth(11).textContent()));

                        // 탈삼진 SO (13번째 td - index 12)
                        pitcher.setStrikeouts(parseInteger(cells.nth(12).textContent()));

                        // 실점 R (14번째 td - index 13)
                        pitcher.setRuns(parseInteger(cells.nth(13).textContent()));

                        // 자책점 ER (15번째 td - index 14)
                        pitcher.setEarnedRuns(parseInteger(cells.nth(14).textContent()));

                        // 방어율 ERA (찾아서 넣기 - 보통 뒤쪽에 있음)
                        // statiz 구조상 ERA는 대략 20번째 정도
                        if (cells.count() > 19) {
                            pitcher.setEra(parseDouble(cells.nth(19).textContent()));
                        }

                        // WHIP (찾아서 넣기 - 보통 더 뒤쪽)
                        if (cells.count() > 20) {
                            pitcher.setWhip(parseDouble(cells.nth(20).textContent()));
                        }

                        allPitchers.add(pitcher);
                        System.out.println("파싱 완료: " + nameText);

                    } catch (Exception e) {
                        System.err.println("투수 데이터 파싱 실패 (행 " + i + "): " + e.getMessage());
                    }
                }
            }

            // 모든 데이터 DB에 저장
            pitcherRepository.saveAll(allPitchers);
            System.out.println("총 " + allPitchers.size() + "명의 투수 데이터 저장 완료");

            browser.close();
        } catch (Exception e) {
            throw new RuntimeException("투수 크롤링 실패: " + e.getMessage(), e);
        }

        return allPitchers;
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

    public List<Pitcher> getAllPitchers() {
        return pitcherRepository.findAll();
    }
}