package com.floorbank.support.evaluation;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.ai.evaluation.Evaluator;

public class ScoringEvaluator implements Evaluator {

    private static final String PROMPT = """
            You are checking an answer from the Floor Bank assistant against the policy text.
            Give a score from 1 to 5:
            5 = correct and complete, 3 = correct but missing something the customer asked, 1 = wrong or not in the policy.
            Give the reason in one sentence.

            Question: {question}

            Policy text:
            {context}

            Answer: {answer}""";

    private final ChatClient judge;
    private final int passScore;

    public ScoringEvaluator(ChatClient.Builder judgeBuilder, int passScore) {
        this.judge = judgeBuilder.build();
        this.passScore = passScore;
    }

    @Override
    public EvaluationResponse evaluate(EvaluationRequest request) {
        Judgement judgement = judge.prompt()
                .user(user -> user.text(PROMPT)
                        .param("question", request.getUserText())
                        .param("context", doGetSupportingData(request))
                        .param("answer", request.getResponseContent()))
                .call()
                .entity(Judgement.class);
        return new EvaluationResponse(judgement.score() >= passScore, judgement.score(),
                judgement.reason(), Map.of());
    }

    record Judgement(int score, String reason) {
    }
}
