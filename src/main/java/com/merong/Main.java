package com.merong;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {

    enum Hand {
        가위, 바위, 보;

        /** 이 손을 이기는 손 반환 */
        Hand beatenBy() {
            return switch (this) {
                case 가위 -> 바위;
                case 바위 -> 보;
                case 보 -> 가위;
            };
        }
    }

    public static void main(String[] args) {
        int totalTrials = 100_000_000;
        int stayWin = 0;
        int switchWin = 0;
        Random random = new Random();
        Hand[] hands = Hand.values();

        System.out.println("=== 몬티홀 문제 (가위바위보 버전) 시뮬레이션 ===");
        System.out.println("시행 횟수: " + String.format("%,d", totalTrials));
        System.out.println();

        // 처음 5번은 상세 출력
        int detailCount = 5;

        for (int i = 0; i < totalTrials; i++) {
            // 1) 컴퓨터가 손을 낸다
            Hand computer = hands[random.nextInt(3)];

            // 2) 정답 = 컴퓨터를 이기는 손
            Hand winning = computer.beatenBy();

            // 3) 사용자가 하나를 선택한다
            Hand userPick = hands[random.nextInt(3)];

            // 4) 호스트가 사용자가 고르지 않은 2개 중 "지는 손" 하나를 공개
            //    (정답이 아닌 것을 공개해야 함)
            List<Hand> remaining = new ArrayList<>();
            for (Hand h : hands) {
                if (h != userPick) {
                    remaining.add(h);
                }
            }

            Hand revealed;
            if (remaining.get(0) == winning) {
                // 첫 번째가 정답이면 두 번째를 공개
                revealed = remaining.get(1);
            } else if (remaining.get(1) == winning) {
                // 두 번째가 정답이면 첫 번째를 공개
                revealed = remaining.get(0);
            } else {
                // 둘 다 정답이 아니면 랜덤으로 하나 공개
                revealed = remaining.get(random.nextInt(2));
            }

            // 5) 바꿨을 때의 선택 = 사용자가 고른 것도, 공개된 것도 아닌 나머지
            Hand switchPick = null;
            for (Hand h : hands) {
                if (h != userPick && h != revealed) {
                    switchPick = h;
                    break;
                }
            }

            // 6) 승리 판정
            boolean stayWins = (userPick == winning);
            boolean switchWins = (switchPick == winning);

            if (stayWins) stayWin++;
            if (switchWins) switchWin++;

            // 상세 출력
            if (i < detailCount) {
                System.out.printf("[시행 %d]%n", i + 1);
                System.out.printf("  컴퓨터: %s → 정답(이기는 손): %s%n", computer, winning);
                System.out.printf("  사용자 선택: %s%n", userPick);
                System.out.printf("  호스트 공개: \"%s는 이기는 경우가 아닙니다\"%n", revealed);
                System.out.printf("  남은 선택지: %s%n", switchPick);
                System.out.printf("  안 바꾸면(%s): %s | 바꾸면(%s): %s%n",
                        userPick, stayWins ? "승리!" : "패배",
                        switchPick, switchWins ? "승리!" : "패배");
                System.out.println();
            }
        }

        System.out.println("========== 결과 ==========");
        System.out.printf("안 바꿨을 때 승률: %,d / %,d = %.2f%%%n",
                stayWin, totalTrials, (stayWin * 100.0 / totalTrials));
        System.out.printf("바꿨을 때 승률:   %,d / %,d = %.2f%%%n",
                switchWin, totalTrials, (switchWin * 100.0 / totalTrials));
        System.out.println();
        System.out.println("→ 몬티홀 문제와 동일하게, 바꾸는 것이 2/3(≈66.67%) 확률로 유리!");
    }
}
