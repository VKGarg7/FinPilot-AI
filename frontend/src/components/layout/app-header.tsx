"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Landmark, Settings, Users, Sparkles } from "lucide-react";
import { cn } from "@/lib/utils";

const NAV_LINKS = [
  { href: "/accounts", label: "Accounts", icon: Landmark },
  { href: "/household", label: "Household", icon: Users },
  { href: "/settings/persona", label: "Settings", icon: Settings },
];

export function AppHeader() {
  const pathname = usePathname();

  if (pathname.startsWith("/onboarding")) return null;

  return (
    <header className="sticky top-0 z-40 border-b border-border/60 bg-background/80 backdrop-blur-xl">
      <div className="mx-auto flex w-full max-w-2xl items-center justify-between px-4 py-3.5">
        <Link href="/accounts" className="group flex items-center gap-2">
          <div className="flex size-8 items-center justify-center rounded-xl bg-gradient-to-br from-primary to-secondary shadow-glow transition-transform group-hover:scale-105">
            <Sparkles className="size-4 text-white" />
          </div>
          <span className="text-base font-bold tracking-tight text-foreground">
            FinPilot <span className="text-gradient">AI</span>
          </span>
        </Link>
        <nav className="flex items-center gap-1">
          {NAV_LINKS.map(({ href, label, icon: Icon }) => {
            const active = pathname === href || pathname.startsWith(`${href}/`);
            return (
              <Link
                key={href}
                href={href}
                className={cn(
                  "relative flex items-center gap-1.5 rounded-full px-3 py-1.5 text-sm font-medium transition-all",
                  active
                    ? "bg-primary/10 text-primary shadow-glow"
                    : "text-muted-foreground hover:bg-hover hover:text-foreground"
                )}
              >
                <Icon className="size-4" />
                {label}
                {active && (
                  <span className="absolute -bottom-0.5 left-1/2 h-0.5 w-4 -translate-x-1/2 rounded-full bg-primary" />
                )}
              </Link>
            );
          })}
        </nav>
      </div>
    </header>
  );
}