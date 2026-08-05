import type { ReactNode } from "react";
import { motion } from "framer-motion";

export function EmptyState({
  icon,
  title,
  description,
  children,
}: {
  icon: ReactNode;
  title: string;
  description: string;
  children?: ReactNode;
}) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4 }}
      className="relative flex flex-col items-center justify-center overflow-hidden rounded-3xl border border-dashed border-border bg-card px-6 py-16 text-center shadow-soft"
    >
      {/* Decorative gradient blobs */}
      <div className="pointer-events-none absolute -left-10 -top-10 size-32 rounded-full bg-gradient-to-br from-primary/10 to-secondary/10 blur-3xl" />
      <div className="pointer-events-none absolute -bottom-10 -right-10 size-32 rounded-full bg-gradient-to-br from-accent/10 to-primary/10 blur-3xl" />

      <motion.div
        initial={{ scale: 0.8, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        transition={{ type: "spring", stiffness: 260, damping: 20, delay: 0.1 }}
        className="relative mb-5 flex size-20 items-center justify-center rounded-full bg-gradient-to-br from-primary/15 to-secondary/15 shadow-glow"
      >
        {icon}
      </motion.div>
      <h2 className="relative text-xl font-bold tracking-tight text-foreground">{title}</h2>
      <p className="relative mt-2 max-w-sm text-sm leading-relaxed text-muted-foreground">{description}</p>
      {children && <div className="relative mt-6">{children}</div>}
    </motion.div>
  );
}