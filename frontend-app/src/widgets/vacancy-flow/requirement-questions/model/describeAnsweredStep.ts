import type { ConsoleI18n } from "@/shared/i18n/consoleI18n";
import type { AnsweredStep } from "./selectAnsweredStep";

/** What the assistant says after an answer. The question inside is the server's text, shown as plain text. */
export function describeAnsweredStep(step: AnsweredStep, strings: ConsoleI18n["strings"]): string {
    switch (step.reply) {
        case "kept":
            return strings("requirementQuestions.kept");
        case "keptAndAllAnswered":
            return strings("requirementQuestions.keptAndAllAnswered");
        case "keptAndNext":
            return strings("requirementQuestions.keptAndNext", {
                question: strings("requirementQuestions.question", { phrase: step.next.phrase }),
            });
        case "questionAgain":
            return strings("requirementQuestions.question", { phrase: step.next.phrase });
    }
}
