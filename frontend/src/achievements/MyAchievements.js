import React, { useEffect, useMemo, useState } from "react";
import achievementMeService from "../services/achievement.me.service";
import { COLORS } from "../static/StaticResources";

function clampPct(current, threshold) {
  const t = Number(threshold) || 0;
  const c = Number(current) || 0;
  if (t <= 0) return 0;
  return Math.max(0, Math.min(100, Math.round((c / t) * 100)));
}

export default function MyAchievements() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState(null);

  useEffect(() => {
    let mounted = true;
    async function load() {
      setLoading(true);
      setErr(null);
      try {
        const data = await achievementMeService.getMyAchievements();
        if (mounted) setItems(Array.isArray(data) ? data : []);
      } catch (e) {
        if (mounted) {
          setErr(e?.message || "Failed to load achievements");
          setItems([]);
        }
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, []);

  const { unlocked, locked } = useMemo(() => {
    const u = [];
    const l = [];
    for (const a of items) {
      if (a?.unlocked) u.push(a);
      else l.push(a);
    }
    return { unlocked: u, locked: l };
  }, [items]);

  return (
    <div
      style={{
        minHeight: "calc(100vh - 56px)",
        backgroundColor: COLORS.appBackground,
        color: COLORS.textPrimary,
        padding: "1.25rem",
      }}
    >
      <div style={{ maxWidth: 1100, margin: "0 auto" }}>
        <h2 style={{ fontWeight: 800, marginBottom: "1rem" }}>My Achievements</h2>

        {loading && (
          <div
            style={{
              backgroundColor: COLORS.cardBackground,
              border: `1px solid ${COLORS.borderGray}`,
              borderRadius: "14px",
              padding: "1rem",
              opacity: 0.9,
            }}
          >
            Loading…
          </div>
        )}

        {!loading && err && (
          <div
            style={{
              backgroundColor: COLORS.cardBackground,
              border: `1px solid ${COLORS.danger}`,
              borderRadius: "14px",
              padding: "1rem",
              color: COLORS.lightGrayText,
            }}
          >
            {err}
          </div>
        )}

        {!loading && !err && (
          <>
            <SectionTitle title={`Unlocked (${unlocked.length})`} />
            {unlocked.length === 0 ? (
              <EmptyCard text="No achievements unlocked yet." />
            ) : (
              <Grid>
                {unlocked.map((a) => (
                  <AchievementCard key={a.achievementId ?? `${a.name}-${a.metric}`} a={a} showProgress={false} />
                ))}
              </Grid>
            )}

            <SectionTitle title={`Locked (${locked.length})`} />
            {locked.length === 0 ? (
              <EmptyCard text="No locked achievements. Nice." />
            ) : (
              <Grid>
                {locked.map((a) => (
                  <AchievementCard key={a.achievementId ?? `${a.name}-${a.metric}`} a={a} showProgress />
                ))}
              </Grid>
            )}
          </>
        )}
      </div>
    </div>
  );
}

function SectionTitle({ title }) {
  return (
    <div style={{ marginTop: "1.25rem", marginBottom: "0.6rem", fontWeight: 700, color: COLORS.emerald }}>
      {title}
    </div>
  );
}

function EmptyCard({ text }) {
  return (
    <div
      style={{
        backgroundColor: COLORS.cardBackground,
        border: `1px solid ${COLORS.borderGray}`,
        borderRadius: "14px",
        padding: "1rem",
        color: COLORS.lightGrayText,
      }}
    >
      {text}
    </div>
  );
}

function Grid({ children }) {
  return (
    <div
      style={{
        display: "grid",
        gridTemplateColumns: "repeat(auto-fit, minmax(280px, 1fr))",
        gap: "0.9rem",
      }}
    >
      {children}
    </div>
  );
}

function AchievementCard({ a, showProgress }) {
  const pct = clampPct(a.progressValue, a.threshold);
  const img = a.badgeImage || "https://cdn-icons-png.flaticon.com/512/5778/5778223.png";

  return (
    <div
      style={{
        backgroundColor: COLORS.cardBackground,
        border: `1px solid ${COLORS.borderGray}`,
        borderRadius: "16px",
        padding: "1rem",
        display: "flex",
        gap: "0.9rem",
        alignItems: "flex-start",
      }}
    >
      <img
        src={img}
        alt={a.name || "Achievement"}
        width="56"
        height="56"
        style={{ borderRadius: 12, backgroundColor: COLORS.iconBackground, objectFit: "cover" }}
        onError={(e) => {
          e.currentTarget.src = "https://cdn-icons-png.flaticon.com/512/5778/5778223.png";
        }}
      />
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ fontWeight: 800, marginBottom: 4 }}>{a.name}</div>
        <div style={{ color: COLORS.lightGrayText, fontSize: "0.9rem", marginBottom: 10 }}>
          {a.description}
        </div>

        <div style={{ display: "flex", gap: 8, flexWrap: "wrap", marginBottom: showProgress ? 10 : 0 }}>
          <Pill text={a.metric} />
          <Pill text={`Threshold: ${a.threshold}`} />
          {a.unlocked && <Pill text="Unlocked" />}
        </div>

        {showProgress && (
          <>
            <div style={{ display: "flex", justifyContent: "space-between", fontSize: "0.85rem", marginBottom: 6 }}>
              <span style={{ color: COLORS.lightGrayText }}>
                Progress: {a.progressValue ?? 0} / {a.threshold ?? 0}
              </span>
              <span style={{ color: COLORS.lightGrayText }}>{pct}%</span>
            </div>

            <div
              style={{
                width: "100%",
                height: 10,
                borderRadius: 999,
                backgroundColor: COLORS.iconBackground,
                overflow: "hidden",
                border: `1px solid ${COLORS.borderGray}`,
              }}
            >
              <div
                style={{
                  width: `${pct}%`,
                  height: "100%",
                  backgroundColor: COLORS.emerald,
                }}
              />
            </div>
          </>
        )}
      </div>
    </div>
  );
}

function Pill({ text }) {
  return (
    <span
      style={{
        display: "inline-flex",
        alignItems: "center",
        padding: "0.2rem 0.55rem",
        borderRadius: 999,
        fontSize: "0.8rem",
        backgroundColor: COLORS.iconBackground,
        color: COLORS.lightGrayText,
        border: `1px solid ${COLORS.borderGray}`,
      }}
    >
      {text}
    </span>
  );
}