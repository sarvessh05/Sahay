---
name: Sahay Connectivity System
colors:
  surface: '#f8f9fa'
  surface-dim: '#d9dadb'
  surface-bright: '#f8f9fa'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f4f5'
  surface-container: '#edeeef'
  surface-container-high: '#e7e8e9'
  surface-container-highest: '#e1e3e4'
  on-surface: '#191c1d'
  on-surface-variant: '#434655'
  inverse-surface: '#2e3132'
  inverse-on-surface: '#f0f1f2'
  outline: '#737686'
  outline-variant: '#c3c6d7'
  surface-tint: '#0053db'
  primary: '#004ac6'
  on-primary: '#ffffff'
  primary-container: '#2563eb'
  on-primary-container: '#eeefff'
  inverse-primary: '#b4c5ff'
  secondary: '#4b41e1'
  on-secondary: '#ffffff'
  secondary-container: '#645efb'
  on-secondary-container: '#fffbff'
  tertiary: '#006242'
  on-tertiary: '#ffffff'
  tertiary-container: '#007d55'
  on-tertiary-container: '#bdffdb'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dbe1ff'
  primary-fixed-dim: '#b4c5ff'
  on-primary-fixed: '#00174b'
  on-primary-fixed-variant: '#003ea8'
  secondary-fixed: '#e2dfff'
  secondary-fixed-dim: '#c3c0ff'
  on-secondary-fixed: '#0f0069'
  on-secondary-fixed-variant: '#3323cc'
  tertiary-fixed: '#6ffbbe'
  tertiary-fixed-dim: '#4edea3'
  on-tertiary-fixed: '#002113'
  on-tertiary-fixed-variant: '#005236'
  background: '#f8f9fa'
  on-background: '#191c1d'
  surface-variant: '#e1e3e4'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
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
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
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
The design system is anchored in the concept of "Resilient Connectivity." It is a professional-grade utility designed for high-stakes P2P communication where reliability is paramount. The aesthetic is **Modern Minimalist with a Technical Edge**, prioritizing functional clarity over decorative flair. 

The UI should evoke a sense of calm authority and technical precision. By utilizing generous whitespace and a disciplined color application, the interface remains unobtrusive, allowing users to focus entirely on signal status and message delivery. The style avoids the "softness" of social media, instead leaning into a structured, tool-like appearance that feels dependable in offline environments.

## Colors
The palette is engineered for high legibility and immediate status recognition. 

- **Connectivity Blue (#2563EB):** Used for primary actions and active networking states. It represents the core infrastructure of the app.
- **Signal Indigo (#4F46E5):** Reserved for secondary navigation elements and deep-link interactive states.
- **Success Green (#10B981):** A high-visibility indicator for "Connected" or "Packet Delivered" states.
- **Warning Amber (#F59E0B):** Specifically utilized for "Weak Signal" or "Mesh Re-routing" notifications.
- **Backgrounds:** A tiered system of neutrals starting from `#FFFFFF` for the base layer, moving to `#F9FAFB` for containers to create subtle contrast without heavy borders.

## Typography
The typography system uses **Inter** for its neutral, highly legible character, ensuring messages are readable even on low-quality displays. **JetBrains Mono** is introduced as a secondary font for technical metadata, signal strengths, and node IDs to reinforce the "utility tool" narrative.

- **Headlines:** Use tight tracking and semi-bold weights to create a strong visual anchor.
- **Body:** Standard weight with generous line height for long-form message threads.
- **Labels:** Technical data should always be set in Mono to distinguish "System Data" from "User Content."

## Layout & Spacing
This design system employs a **strict 4px baseline grid** to ensure mathematical precision in element alignment. 

- **Grid:** A 12-column fluid grid for desktop and a 4-column grid for mobile.
- **Rhythm:** Spacing between related components (e.g., a message and its timestamp) should be 4px or 8px. Spacing between unrelated sections should be 24px or 32px.
- **Safe Zones:** High-priority status indicators (Signal Strength, Battery) are locked to the top-right corner with a consistent 16px padding from the screen edge.

## Elevation & Depth
Elevation is handled through **Tonal Layering** rather than heavy drop shadows to maintain a clean, professional profile.

- **Level 0 (Base):** White (#FFFFFF) for the main background.
- **Level 1 (Surface):** Light Gray (#F9FAFB) for inset containers, such as message bubbles or sidebar navigation.
- **Level 2 (Active):** A very soft, diffused shadow (0px 4px 12px rgba(0, 0, 0, 0.05)) is used only for floating elements like Action Buttons or Modals.
- **Outlines:** Use a 1px solid border (#E5E7EB) for input fields and card boundaries to define structure without adding visual "weight."

## Shapes
The shape language is "Soft-Technical." Elements use a **0.5rem (8px)** base radius. This provides a modern feel that is approachable but remains structural. 

- **Buttons & Inputs:** Use the standard 8px radius.
- **Status Pills:** Use a full "Pill" radius (999px) to distinguish them from interactive buttons.
- **Large Containers:** Cards and Modals scale up to a **1rem (16px)** radius to soften the larger footprint on the screen.

## Components
- **Buttons:** Primary buttons use a solid Connectivity Blue fill with white text. Secondary buttons use a transparent background with a 1px Blue border.
- **Status Indicators:** A small circular "Signal Dot" sits next to node names. Use the Success Green for active P2P links and Warning Amber for nodes with high latency.
- **Input Fields:** Flat design with a light gray fill (#F3F4F6) and a 1px border that turns Connectivity Blue on focus.
- **Message Bubbles:** Outgoing messages use a light Indigo tint; incoming messages remain white with a subtle gray border to differentiate the "Self" vs "Other" in the P2P stream.
- **Node Cards:** Used in the "Network Map" view. These should display the Node ID in JetBrains Mono and the distance/signal strength as a prominent label.
- **Progress Bars:** Thin, 4px height bars used for file transfers, using a solid blue fill against a light gray track.