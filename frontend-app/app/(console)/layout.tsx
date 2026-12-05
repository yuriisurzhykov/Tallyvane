import { ConsoleRoute } from "@/app/routes";
import { ConsoleI18nProvider } from "@/shared/i18n";
import { getServerConsoleLanguage } from "@/shared/i18n/server";

export default async function ConsoleLayout({ children }: { readonly children: React.ReactNode }) {
    const language = await getServerConsoleLanguage();

    return (
        <div lang={language.locale}>
            <ConsoleI18nProvider locale={language.locale} preference={language.preference}>
                <ConsoleRoute>{children}</ConsoleRoute>
            </ConsoleI18nProvider>
        </div>
    );
}
