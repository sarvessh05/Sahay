---
name: Emerald Zenith
colors:
  surface: '#131313'
  surface-dim: '#131313'
  surface-bright: '#3a3939'
  surface-container-lowest: '#0e0e0e'
  surface-container-low: '#1c1b1b'
  surface-container: '#201f1f'
  surface-container-high: '#2a2a2a'
  surface-container-highest: '#353534'
  on-surface: '#e5e2e1'
  on-surface-variant: '#bbcabf'
  inverse-surface: '#e5e2e1'
  inverse-on-surface: '#313030'
  outline: '#86948a'
  outline-variant: '#3c4a42'
  surface-tint: '#4edea3'
  primary: '#4edea3'
  on-primary: '#003824'
  primary-container: '#10b981'
  on-primary-container: '#00422b'
  inverse-primary: '#006c49'
  secondary: '#adc6ff'
  on-secondary: '#002e6a'
  secondary-container: '#0566d9'
  on-secondary-container: '#e6ecff'
  tertiary: '#ffb95f'
  on-tertiary: '#472a00'
  tertiary-container: '#e29100'
  on-tertiary-container: '#523200'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#6ffbbe'
  primary-fixed-dim: '#4edea3'
  on-primary-fixed: '#002113'
  on-primary-fixed-variant: '#005236'
  secondary-fixed: '#d8e2ff'
  secondary-fixed-dim: '#adc6ff'
  on-secondary-fixed: '#001a42'
  on-secondary-fixed-variant: '#004395'
  tertiary-fixed: '#ffddb8'
  tertiary-fixed-dim: '#ffb95f'
  on-tertiary-fixed: '#2a1700'
  on-tertiary-fixed-variant: '#653e00'
  background: '#131313'
  on-background: '#e5e2e1'
  surface-variant: '#353534'
  surface-deep: '#0a0a0a'
  surface-charcoal: '#171717'
  surface-elevated: '#262626'
  text-heading: '#ffffff'
  text-body: '#d4d4d4'
  text-muted: '#737373'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-caps:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.05em
  status-code:
    fontFamily: JetBrains Mono
    fontSize: 13px
    fontWeight: '500'
    lineHeight: 18px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 4px
  gutter: 16px
  margin-mobile: 16px
  margin-desktop: 32px
  container-max: 1200px
---

## Brand & Style

This design system is anchored in "Technical Resilience," evolving into a high-performance dark theme optimized for low-light environments and mission-critical reliability. The aesthetic shifts toward **Modern Minimalism with a Technical Edge**, utilizing deep charcoal tones and high-visibility accents to ensure zero-distraction utility.

The UI evokes a sense of stealth, precision, and authority. By stripping away non-essential decorative elements and focusing on a high-contrast "Signal Emerald" accent, the interface feels like a sophisticated professional tool. It prioritizes functional clarity, where the dark canvas allows technical data and communication streams to pop with luminous intensity.

## Colors

The palette is engineered for a "Lights-Out" operational environment, emphasizing extreme legibility and status recognition through a high-contrast dark scheme.

- **Signal Emerald (#10B981):** The primary visibility driver. Used for active connections, primary actions, and success states. It serves as a high-vis beacon against the dark background.
- **Utility Blue (#3B82F6):** Reserved for secondary interactive elements and info-level metadata.
- **Alert Amber (#F59E0B):** Strictly for warnings, latency issues, or pending actions.
- **Neutrals:** The background hierarchy starts at a near-black base (`#0A0A0A`), rising to a deep charcoal (`#171717`) for containers, and a lighter elevated surface (`#262626`) for interactive components.
- **Typography:** Headlines are rendered in crisp white for maximum hierarchy, while body text uses a softened light gray to reduce eye strain during extended use.

## Typography

This design system utilizes **Inter** for primary communication due to its exceptional legibility on digital screens. For technical data and system-level metadata, **JetBrains Mono** is employed to provide a distinct visual "voice" for machine-generated information.

- **Information Hierarchy:** White headings create clear structural anchors. Light gray body text maintains a comfortable reading contrast ratio against deep backgrounds.
- **Technical Metadata:** Any data representing signal strength, node IDs, or timestamps must be set in JetBrains Mono to distinguish it from user-generated content.
- **Scaling:** Headlines scale down for mobile devices to maintain density, ensuring that critical status information remains visible without excessive scrolling.

## Layout & Spacing

A strict **4px baseline grid** governs all spatial relationships, ensuring mathematical precision.

- **Grid System:** A 12-column fluid grid for desktop and a 4-column grid for mobile. Use the 1200px max-container for centered layouts.
- **Rhythmic Spacing:** Small increments (4px, 8px) are used for internal component grouping (e.g., label to input). Larger increments (24px, 32px) separate distinct functional sections.
- **Layout Philosophy:** The design follows a "Fixed-Fluid" model where sidebars and navigation elements remain fixed, while content areas fluidly adapt to the remaining viewport width.

## Elevation & Depth

In this dark-themed design system, depth is conveyed through **Tonal Layers** and **Low-contrast Outlines** rather than traditional shadows, which can appear "muddy" on near-black backgrounds.

- **Base Layer:** The deepest `#0A0A0A` is used for the primary application background.
- **Surface Layer:** Surfaces that house content (cards, message threads) use `#171717`.
- **Interactive Layer:** Active inputs or hovered cards use `#262626` to visually "lift" toward the user.
- **Borders:** Use subtle 1px solid outlines (`#404040`) to define boundaries between dark surfaces. Avoid drop shadows unless they are highly diffused and tinted with the Primary Emerald for a "glow" effect on high-priority modals.

## Shapes

The shape language is "Soft-Technical." It balances the harshness of a dark, high-contrast theme with approachable rounded corners.

- **Standard Elements:** Buttons, input fields, and small cards use a **0.5rem (8px)** radius.
- **Large Containers:** Modals and main content panels use a **1rem (16px)** radius to feel more integrated into the overall UI.
- **Status Indicators:** Signal dots and status badges use a **Full (Pill)** radius to distinguish them from rectangular interactive buttons.

## Components

- **Buttons:** Primary buttons use a solid **Signal Emerald** fill with black text for maximum contrast. Secondary buttons use a 1px emerald border with emerald text.
- **Input Fields:** Styled with a deep charcoal fill (`#171717`) and a subtle border. On focus, the border transitions to Signal Emerald with a soft outer glow.
- **Status Indicators:** Use a "Signal Dot" pattern. Green (#10B981) for Active/Connected, Amber (#F59E0B) for Latency, and Red for Disconnected.
- **Message Bubbles:** Outgoing messages use a deep Signal Emerald tint (15% opacity) with an emerald border; incoming messages use the elevated charcoal surface (`#262626`) with a neutral border.
- **Chips & Labels:** Technical labels (set in JetBrains Mono) use a light gray text on a `#262626` background.
- **Cards:** Cards should have no shadow; instead, they are defined by a 1px border (`#404040`) and a slightly lighter background than the base.