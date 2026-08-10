---
name: Industrial MD3 Enterprise
colors:
  surface: '#f9f9f9'
  surface-dim: '#dadada'
  surface-bright: '#f9f9f9'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3f3'
  surface-container: '#eeeeee'
  surface-container-high: '#e8e8e8'
  surface-container-highest: '#e2e2e2'
  on-surface: '#1a1c1c'
  on-surface-variant: '#454652'
  inverse-surface: '#2f3131'
  inverse-on-surface: '#f1f1f1'
  outline: '#767683'
  outline-variant: '#c6c5d4'
  surface-tint: '#4c56af'
  primary: '#000666'
  on-primary: '#ffffff'
  primary-container: '#1a237e'
  on-primary-container: '#8690ee'
  inverse-primary: '#bdc2ff'
  secondary: '#4c616c'
  on-secondary: '#ffffff'
  secondary-container: '#cfe6f2'
  on-secondary-container: '#526772'
  tertiary: '#001f21'
  on-tertiary: '#ffffff'
  tertiary-container: '#003638'
  on-tertiary-container: '#5aa3a7'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#e0e0ff'
  primary-fixed-dim: '#bdc2ff'
  on-primary-fixed: '#000767'
  on-primary-fixed-variant: '#343d96'
  secondary-fixed: '#cfe6f2'
  secondary-fixed-dim: '#b4cad6'
  on-secondary-fixed: '#071e27'
  on-secondary-fixed-variant: '#354a53'
  tertiary-fixed: '#a6eff3'
  tertiary-fixed-dim: '#8ad3d7'
  on-tertiary-fixed: '#002021'
  on-tertiary-fixed-variant: '#004f53'
  background: '#f9f9f9'
  on-background: '#1a1c1c'
  surface-variant: '#e2e2e2'
typography:
  headline-lg:
    fontFamily: Roboto Flex
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: 0px
  headline-md:
    fontFamily: Roboto Flex
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: 0px
  headline-sm:
    fontFamily: Roboto Flex
    fontSize: 20px
    fontWeight: '500'
    lineHeight: 28px
    letterSpacing: 0px
  body-lg:
    fontFamily: Roboto Flex
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0.5px
  body-md:
    fontFamily: Roboto Flex
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.25px
  label-lg:
    fontFamily: JetBrains Mono
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.5px
  headline-lg-mobile:
    fontFamily: Roboto Flex
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  base: 8px
  margin-mobile: 16px
  margin-tablet: 24px
  margin-desktop: 32px
  gutter: 16px
  touch-target: 48px
---

## Brand & Style
This design system is engineered for high-utility industrial and enterprise environments where clarity and reliability are paramount. It adopts the **Corporate / Modern** aesthetic, specifically leveraging the logic of Material Design 3 (MD3) to provide a familiar, systematic interface for professionals.

The target audience consists of field technicians, logistics managers, and utility operators who require a "tool-like" interface that stays out of the way. The UI evokes a sense of **precision and stability** through a disciplined adherence to grid systems, a sober color palette, and high-contrast typography. It avoids decorative flourishes in favor of functional density and clear affordances.

## Colors
The palette is rooted in a **Deep Navy (Indigo 900)** primary color to convey authority and trust. The background is a clean, crisp white to ensure maximum legibility during data entry and scanning.

- **Primary:** Deep Navy (#1A237E) for key actions and active states.
- **Secondary:** Blue-Grey (#455A64) for utility icons and secondary information.
- **Surface:** Pure White (#FFFFFF) for main containers and background to minimize eye strain.
- **Outline:** Subtle Grey (#BDBDBD) for component boundaries and dividers.
- **Functional:** High-saturation Green and Red are reserved strictly for status indicators (Success/Error) to ensure they "pop" against the otherwise neutral canvas.

## Typography
The system uses **Roboto Flex** for its mechanical precision and extreme readability across varying screen densities. For technical data—such as serial numbers, timestamps, and measurements—**JetBrains Mono** is utilized as the label font to provide distinct character separation and a professional "data-first" feel.

- **Headlines:** Bold and direct, using tighter tracking for immediate recognition.
- **Body:** Optimized for scanning with generous line heights and standard weights.
- **Labels:** Monospaced and uppercase where appropriate (e.g., status tags) to differentiate metadata from content.

## Layout & Spacing
The layout follows a **Fluid Grid** model based on an 8dp square module. 

- **Mobile:** 4-column grid with 16px margins.
- **Tablet/Desktop:** 12-column grid with 24px-32px margins.
- **Touch Targets:** A minimum 48x48dp area is enforced for all interactive elements to accommodate gloved hands or rapid-fire interaction in industrial settings.
- **Density:** The system favors a "comfortable" density for mobile forms and a "compact" density for desktop data tables.

## Elevation & Depth
This design system utilizes **Tonal Layers** and **Low-Contrast Outlines** rather than heavy shadows to indicate hierarchy. This ensures the UI remains legible in high-glare or outdoor environments.

- **Level 0 (Surface):** White background.
- **Level 1 (Cards/Lists):** Indicated by a 1px #BDBDBD outline. No shadow.
- **Level 2 (Modals/Menus):** Subtle elevation using a high-diffusion, low-opacity shadow (4% opacity black) to separate transient UI from the main canvas.
- **Active States:** Highlighted through 2px primary-colored borders or a light tonal tint (Primary 5% opacity).

## Shapes
The shape language is **Soft (0.25rem / 4px)**. This minimal rounding maintains the structural, "engineered" feel of the application while preventing the visual harshness of sharp corners.

- **Buttons & Inputs:** 4px radius.
- **Cards & Modals:** 8px radius (rounded-lg) to provide a containerized feel.
- **Selection Controls:** Checkboxes use a 2px radius; Radio buttons remain circular as per standard affordance.

## Components
- **Text Fields:** Exclusively use the **Outlined** variant. Labels should be persistent or move to the outline stroke on focus. Use "Exposed Dropdowns" for selections to keep options visible.
- **Buttons:** Primary buttons are fully filled with Deep Navy. Secondary actions use the Outlined style. Tertiary actions use text-only with the Primary color.
- **Lists:** High-density, single or two-line lists. Each item is separated by a 1px #EEEEEE divider. Icons are centered vertically in a 24dp box.
- **Chips:** Used for filtering and status tags. These should have a 1px stroke and monospaced text labels.
- **Data Tables:** For tablet/desktop, use a fixed header with "Zebra Striping" (alternating #F5F5F5 rows) to aid horizontal scanning of wide datasets.
- **Snackbars:** Dark grey background with high-contrast White/Green/Red text for immediate system feedback.