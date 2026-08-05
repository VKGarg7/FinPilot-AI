import { ShieldCheck, TrendingUp, Wallet, Sparkles as SparklesIcon } from "lucide-react";
import type { PersonaOption } from "@/lib/api/persona-types";
import { personaVisual } from "@/components/persona/persona-meta";

const AI_TONE_COPY: Record<string, string> = {
  STUDENT: "Simple, encouraging language with the basics explained as you go.",
  WORKING_PROFESSIONAL: "Clear and actionable — explains concepts concisely, keeps it practical.",
  MANAGING_A_FAMILY: "Warm and practical, focused on shared goals and household planning.",
  FREELANCER_GIG_WORKER: "Direct guidance on smoothing variable income and tax provisioning.",
  BUSINESS_OWNER: "Sharper detail on cash flow, expenses, and business health.",
  RETIRED: "Calm, safety-first framing focused on preserving what you've built.",
  FINANCIAL_ADVISOR: "Technical and terse — assumes fluency, skips the basics.",
};

const PRIORITIES: Record<string, string[]> = {
  STUDENT: ["Build a savings habit", "Track spending"],
  WORKING_PROFESSIONAL: ["Build emergency fund", "Grow your investments"],
  MANAGING_A_FAMILY: ["Plan shared expenses", "Build emergency fund"],
  FREELANCER_GIG_WORKER: ["Smooth income swings", "Set aside for taxes"],
  BUSINESS_OWNER: ["Track cash flow", "Separate business & personal"],
  RETIRED: ["Preserve capital", "Plan withdrawals"],
  FINANCIAL_ADVISOR: ["Manage client AUM", "Track practice tasks"],
};

export function DashboardPreviewPanel({ option }: { option: PersonaOption | null }) {
  const visual = option ? personaVisual(option.persona) : null;
  const Icon = visual?.icon ?? Wallet;
  const tone = option ? AI_TONE_COPY[option.persona] ?? AI_TONE_COPY.WORKING_PROFESSIONAL : null;
  const priorities = option ? PRIORITIES[option.persona] ?? PRIORITIES.WORKING_PROFESSIONAL : [];

  return (
    <div className="rounded-2xl border border-border bg-card p-5 shadow-soft">
      <p className="text-sm font-semibold text-foreground">Here&apos;s what you&apos;ll see</p>
      <p className="mt-0.5 text-xs text-muted-foreground">Preview of your personalized dashboard</p>

      <div className="mt-4 rounded-xl border border-border bg-muted p-4">
        <div className="flex items-center gap-2">
          <div
            className={`flex size-8 items-center justify-center rounded-full bg-gradient-to-br ${
              visual?.gradient ?? "from-muted-foreground to-muted-foreground/70"
            }`}
          >
            <Icon className="size-4 text-white" />
          </div>
          <div>
            <p className="text-xs font-medium text-foreground">Good morning 👋</p>
            <p className="text-[11px] text-muted-foreground">{option?.label ?? "Pick a persona to preview"}</p>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-3 gap-2 text-center">
          <div className="rounded-lg bg-card p-2 shadow-soft">
            <TrendingUp className="mx-auto size-3.5 text-secondary" />
            <p className="mt-1 text-[10px] text-muted-foreground">Net worth</p>
          </div>
          <div className="rounded-lg bg-card p-2 shadow-soft">
            <Wallet className="mx-auto size-3.5 text-warning" />
            <p className="mt-1 text-[10px] text-muted-foreground">Savings</p>
          </div>
          <div className="rounded-lg bg-card p-2 shadow-soft">
            <SparklesIcon className="mx-auto size-3.5 text-primary" />
            <p className="mt-1 text-[10px] text-muted-foreground">Insights</p>
          </div>
        </div>
      </div>

      <div className="mt-4">
        <p className="text-xs font-medium text-foreground">Top priorities for you</p>
        <ul className="mt-2 space-y-1.5">
          {priorities.map((p) => (
            <li key={p} className="flex items-center gap-2 text-xs text-muted-foreground">
              <span className="size-1 rounded-full bg-primary" />
              {p}
            </li>
          ))}
        </ul>
      </div>

      <div className="mt-4 rounded-xl border border-border bg-muted p-3">
        <p className="text-xs font-medium text-foreground">AI assistant tone</p>
        <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
          {tone ?? "Select a persona above to see how FinPilot AI adapts its tone for you."}
        </p>
      </div>
    </div>
  );
}

export function WhyItMattersPanel() {
  const items = [
    { icon: SparklesIcon, title: "Dashboard that fits your life", body: "We show what's most relevant to your stage." },
    { icon: TrendingUp, title: "AI tone that connects", body: "Conversations adapt to your knowledge and needs." },
    { icon: Wallet, title: "Content that helps you grow", body: "We prioritize what matters most to you right now." },
  ];

  return (
    <div className="rounded-2xl border border-border bg-card p-5 shadow-soft">
      <p className="text-sm font-semibold text-foreground">Why personalization matters</p>
      <div className="mt-4 space-y-4">
        {items.map(({ icon: Icon, title, body }) => (
          <div key={title} className="flex items-start gap-3">
            <div className="flex size-8 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary">
              <Icon className="size-4" />
            </div>
            <div>
              <p className="text-xs font-medium text-foreground">{title}</p>
              <p className="mt-0.5 text-xs leading-relaxed text-muted-foreground">{body}</p>
            </div>
          </div>
        ))}
      </div>

      <div className="mt-5 rounded-xl border border-secondary/20 bg-secondary/10 p-3">
        <div className="flex items-center gap-2">
          <ShieldCheck className="size-4 text-secondary" />
          <p className="text-xs font-medium text-foreground">Your data. Your control.</p>
        </div>
        <p className="mt-1 text-[11px] leading-relaxed text-muted-foreground">
          We personalize your experience, not your privacy. You&apos;re always in control.
        </p>
      </div>
    </div>
  );
}
