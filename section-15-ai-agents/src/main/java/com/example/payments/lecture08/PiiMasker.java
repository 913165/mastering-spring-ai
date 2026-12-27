package com.example.payments.lecture08;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;

/**
 * Lecture 8: your own helper, not part of Spring AI.
 * Replaces emails and card numbers in the user's text and in tool results.
 */
public final class PiiMasker {

	private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");

	private static final Pattern CARD = Pattern.compile("\\b\\d{4}(?:[ -]?\\d{4}){2,3}\\b");

	private PiiMasker() {
	}

	public static Prompt mask(Prompt prompt) {
		int[] found = new int[2]; // emails, cards
		List<Message> masked = new ArrayList<>();
		for (Message m : prompt.getInstructions()) {
			if (m instanceof UserMessage user) {
				masked.add(user.mutate().text(mask(user.getText(), found)).build());
			}
			else if (m instanceof ToolResponseMessage tool) {
				List<ToolResponse> responses = tool.getResponses().stream()
					.map(r -> new ToolResponse(r.id(), r.name(), mask(r.responseData(), found)))
					.toList();
				masked.add(tool.mutate().responses(responses).build());
			}
			else {
				masked.add(m);
			}
		}
		System.out.println("  [guardrail] model call: masked " + found[0] + " email(s), " + found[1] + " card number(s)");
		return prompt.mutate().messages(masked).build();
	}

	private static String mask(String text, int[] found) {
		if (text == null) {
			return null;
		}
		text = replace(EMAIL, text, "[email]", found, 0);
		return replace(CARD, text, "[card]", found, 1);
	}

	private static String replace(Pattern p, String text, String with, int[] found, int slot) {
		Matcher m = p.matcher(text);
		StringBuilder sb = new StringBuilder();
		while (m.find()) {
			found[slot]++;
			m.appendReplacement(sb, Matcher.quoteReplacement(with));
		}
		m.appendTail(sb);
		return sb.toString();
	}

}
