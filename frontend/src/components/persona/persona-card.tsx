import { motion } from "framer-motion";
import { Check } from "lucide-react";
import type { PersonaOption } from "@/lib/api/persona-types";
import { personaVisual } from "@/components/persona/persona-meta";

export function PersonaCard({
  option,
  selected,
  onSelect,
}: {
  option: PersonaOption;
  selected: boolean;
  onSelect: () => void;
}) {
  const visual = personaVisual(option.persona);
  const Icon = visual.icon;

  return (
    <motion.button
      type="button"
      onClick={onSelect}
      aria-pressed={selected}
      whileHover={{ y: -3 }}
      transition={{ duration: 0.2 }}
      className={`relative flex w-full flex-col items-center gap-3 rounded-2xl border bg-card p-5 text-center shadow-soft transition-colors ${
        selected
          ? "border-primary ring-2 ring-primary/30"
          : "border-border hover:border-primary/40 hover:bg-hover"
      }`}
    >
      {selected && (
        <span className="absolute right-3 top-3 flex size-5 items-center justify-center rounded-full bg-primary text-primary-foreground">
          <Check className="size-3" strokeWidth={3} />
        </span>
      )}
      <div
        className={`flex size-14 items-center justify-center rounded-full bg-gradient-to-br ${visual.gradient} shadow-soft`}
      >
        <Icon className="size-6 text-white" />
      </div>
      <div>
        <p className="font-semibold text-foreground">{option.label}</p>
        <p className="mt-1 text-xs text-muted-foreground">{option.description}</p>
      </div>
      <span
        className={`mt-1 size-4 rounded-full border-2 ${
          selected ? "border-primary bg-primary" : "border-border"
        }`}
      />
    </motion.button>
  );
}
