"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { motion } from "framer-motion";
import { CheckCircle2, AlertTriangle, RotateCcw } from "lucide-react";
import { Button, buttonVariants } from "@/components/ui/button";
import { useLinkFlowStore } from "@/lib/stores/link-flow-store";

export function ResultStep() {
  const store = useLinkFlowStore();
  const result = store.callbackResult;
  const router = useRouter();

  function startOver() {
    store.reset();
    router.push("/accounts/link");
  }

  const notCompleted = result && "status" in result && result.status === "NOT_COMPLETED";
  const syncFailed = result && "status" in result && result.status === "SYNC_FAILED";
  const linked = Array.isArray(result) && result.length > 0;

  if (notCompleted) {
    return (
      <ResultShell
        icon={<AlertTriangle className="size-8 text-warning" />}
        iconBg="bg-warning/15"
        title="Linking was not completed"
        description="try again or link a different account"
        primary={{ label: "Try again", onClick: startOver }}
      />
    );
  }

  if (syncFailed) {
    return (
      <ResultShell
        icon={<AlertTriangle className="size-8 text-destructive" />}
        iconBg="bg-destructive/10"
        title="We couldn't complete syncing"
        description="This is taking longer than expected — we'll notify you once it's ready, or you can retry now from Linked Accounts."
        primary={{ label: "View linked accounts", href: "/accounts" }}
        secondary={{ label: "Link another account", onClick: startOver }}
      />
    );
  }

  if (linked) {
    return (
      <ResultShell
        icon={<CheckCircle2 className="size-9 text-white" />}
        iconBg="bg-gradient-to-br from-secondary to-secondary/70"
        title="Account linked successfully!"
        description="We're syncing your data. You'll see transactions and balances shortly."
        primary={{ label: "Go to accounts", href: "/accounts" }}
        secondary={{ label: "Add another account", onClick: startOver }}
        celebrate
      />
    );
  }

  return (
    <ResultShell
      icon={<RotateCcw className="size-8 text-muted-foreground" />}
      iconBg="bg-muted"
      title="Finishing up..."
      description="Hang tight while we confirm the result."
    />
  );
}

function ResultShell({
  icon,
  iconBg,
  title,
  description,
  primary,
  secondary,
  celebrate,
}: {
  icon: React.ReactNode;
  iconBg: string;
  title: string;
  description: string;
  primary?: { label: string; href?: string; onClick?: () => void };
  secondary?: { label: string; onClick: () => void };
  celebrate?: boolean;
}) {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.5 }}
      className="relative flex flex-col items-center overflow-hidden py-14 text-center"
    >
      {celebrate && <Confetti />}
      <motion.div
        initial={{ scale: 0 }}
        animate={{ scale: 1 }}
        transition={{ type: "spring", stiffness: 260, damping: 18, delay: 0.1 }}
        className={`relative z-10 mb-5 flex size-20 items-center justify-center rounded-full shadow-soft ${iconBg}`}
      >
        {icon}
      </motion.div>
      <h1 className="relative z-10 text-xl font-bold tracking-tight text-foreground">{title}</h1>
      <p className="relative z-10 mt-2 max-w-sm text-sm text-muted-foreground">{description}</p>
      <div className="relative z-10 mt-7 flex gap-3">
        {primary &&
          (primary.href ? (
            <Link href={primary.href} className={buttonVariants({ size: "lg" })}>
              {primary.label}
            </Link>
          ) : (
            <Button size="lg" onClick={primary.onClick}>
              {primary.label}
            </Button>
          ))}
        {secondary && (
          <Button size="lg" variant="outline" onClick={secondary.onClick}>
            {secondary.label}
          </Button>
        )}
      </div>
    </motion.div>
  );
}

const CONFETTI_COLORS = ["#F2994A", "#6FCF97", "#56CCF2", "#F2C94C"];

function Confetti() {
  const pieces = Array.from({ length: 16 });
  return (
    <div className="pointer-events-none absolute inset-0 z-0">
      {pieces.map((_, i) => {
        const left = (i / pieces.length) * 100 + (i % 2 === 0 ? 2 : -2);
        const color = CONFETTI_COLORS[i % CONFETTI_COLORS.length];
        return (
          <motion.span
            key={i}
            initial={{ y: -20, x: `${left}%`, opacity: 0, rotate: 0 }}
            animate={{ y: 140, opacity: [0, 1, 1, 0], rotate: 180 }}
            transition={{ duration: 1.6, delay: 0.15 + i * 0.03, ease: "easeOut" }}
            className="absolute top-0 block size-2 rounded-sm"
            style={{ backgroundColor: color }}
          />
        );
      })}
    </div>
  );
}
