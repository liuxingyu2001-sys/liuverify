package com.liuxingyu.liuverify.util;

import java.util.concurrent.ThreadLocalRandom;

public class MathGenerator {

    private final int minNumber;
    private final int maxNumber;

    public MathGenerator(int minNumber, int maxNumber) {
        this.minNumber = minNumber;
        this.maxNumber = maxNumber;
    }

    public MathQuestion generate() {
        int range = maxNumber - minNumber + 1;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int num1 = random.nextInt(range) + minNumber;
        int num2 = random.nextInt(range) + minNumber;
        int answer = num1 + num2;
        String question = num1 + " + " + num2 + " = ?";
        return new MathQuestion(question, answer);
    }

    public static class MathQuestion {
        private final String question;
        private final int answer;

        public MathQuestion(String question, int answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public int getAnswer() {
            return answer;
        }
    }
}
