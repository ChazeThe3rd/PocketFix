package com.pocketfix.app.data.local.entity

object SeedComponentGuides {

    val items: List<ComponentGuideEntity> = listOf(
        ComponentGuideEntity(
            canonicalName = "Electrolytic Capacitor",
            category = "Passive · Energy Storage",
            aliases = "electrolytic capacitor,capacitor,cap,uf,µf,mf,c",
            plainEnglishSummary = "Stores and smooths DC voltage and filters ripple noise on power rails. Polarized—installing it backward can burst the casing.",
            failureSigns = "Bulging or split top vent, crusty brown/white electrolyte leak at base, buzzing power supply, or random reboots under load.",
            safetyWarning = "Large filter capacitors (especially on mains/SMPS boards) can hold high voltage after unplugging. Discharge safely through a resistor before touching leads.",
            multimeterCheck = "Power OFF: set to Continuity/Resistance first to rule out a dead short across pads, or measure capacitance with a capacitor meter mode; compare against printed uF rating."
        ),
        ComponentGuideEntity(
            canonicalName = "Ceramic Capacitor (MLCC)",
            category = "Passive · Filtering",
            aliases = "ceramic capacitor,mlcc,nf,pf,capacitor,c",
            plainEnglishSummary = "Non-polarized high-frequency decoupling and timing capacitor used right next to ICs and clock lines.",
            failureSigns = "Micro-cracks from board flex or thermal shock, often failing as a low-resistance short across a power rail rather than bulging.",
            safetyWarning = "Always remove power before probing tight SMD pads so slip probes don't bridge adjacent pins.",
            multimeterCheck = "Power OFF: set multimeter to Continuity/Beeping mode and test across the two ends—a direct short beep on a signal/decoupling cap often points to a fault."
        ),
        ComponentGuideEntity(
            canonicalName = "Resistor",
            category = "Passive · Current Limiting",
            aliases = "axial resistor,resistor,ohm,ω,r",
            plainEnglishSummary = "Limits current, sets voltage dividers, or pulls pins high/low according to Ohm's law.",
            failureSigns = "Charred or darkened body, cracked coating, open circuit (infinite resistance), or drifted resistance value.",
            safetyWarning = "Power resistors get hot during normal operation—let them cool before touching.",
            multimeterCheck = "Power OFF: switch to Resistance (Ω) mode. Lift one leg or isolate from parallel paths if the reading looks unexpectedly low, then compare to color bands or code."
        ),
        ComponentGuideEntity(
            canonicalName = "Fuse",
            category = "Circuit Protection",
            aliases = "fuse,f,slow blow,fast blow",
            plainEnglishSummary = "Sacrificial link designed to melt open when current exceeds a safe limit, protecting wiring and upstream parts from fire.",
            failureSigns = "Darkened glass/ceramic window, broken internal wire/element, or zero current flow despite input power being present.",
            safetyWarning = "NEVER bridge a blown fuse with foil or wire, and never fit a higher-amp fuse than rated—find out what caused the overcurrent first.",
            multimeterCheck = "Power OFF: set multimeter to Continuity mode and touch both end caps. A good fuse beeps (~0 Ω); an open/blown fuse shows OL (open loop) with no beep."
        ),
        ComponentGuideEntity(
            canonicalName = "Rectifier / Schottky Diode",
            category = "Semiconductor · One-Way Valve",
            aliases = "diode,schottky,rectifier,zener,d",
            plainEnglishSummary = "Lets current flow mainly in one direction (from anode to cathode, marked by a stripe/band) for rectification or flyback protection.",
            failureSigns = "Shorted in both directions (blowing fuses/popping breakers), open in both directions, or leaky reverse behavior.",
            safetyWarning = "Check whether the circuit is isolated from mains AC before probing live boards.",
            multimeterCheck = "Power OFF: use Diode mode. Red probe on anode, black on cathode (banded end) should read ~0.2V–0.7V; reversing probes should read OL."
        ),
        ComponentGuideEntity(
            canonicalName = "Bipolar Transistor (BJT)",
            category = "Semiconductor · Switch / Amplifier",
            aliases = "transistor,bjt,npn,pnp,q",
            plainEnglishSummary = "Three-pin (Base, Collector, Emitter) switch or amplifier where a small base current controls a larger collector-emitter path.",
            failureSigns = "Collector-to-emitter shorted together, open base junction, or overheating load due to weak base drive.",
            safetyWarning = "Keep fingers clear of exposed driver stages and heat sinks when testing energized circuits.",
            multimeterCheck = "Power OFF: set to Diode mode. Identify Base, then test Base-to-Collector and Base-to-Emitter forward drops (~0.6V–0.7V) and verify C-to-E is not shorted."
        ),
        ComponentGuideEntity(
            canonicalName = "MOSFET",
            category = "Semiconductor · High-Speed Switch",
            aliases = "mosfet,fet,n-channel,p-channel,q",
            plainEnglishSummary = "Voltage-controlled Gate-Drain-Source transistor widely used in switching supplies, motor drivers, and DC-DC converters.",
            failureSigns = "Gate-to-Source or Drain-to-Source dead short—frequently happens alongside a blown gate resistor or controller IC.",
            safetyWarning = "MOSFET gates are static-sensitive (ESD) and switching stages can carry hazardous DC voltages.",
            multimeterCheck = "Power OFF: use Diode/Resistance mode to check for shorts between D-S, G-S, and G-D; body diode typically reads ~0.4V–0.7V in one direction."
        ),
        ComponentGuideEntity(
            canonicalName = "Voltage Regulator IC",
            category = "Power Management · IC",
            aliases = "voltage regulator,regulator,ldo,buck,7805,ams1117,u",
            plainEnglishSummary = "Steps down a higher input voltage to a steady regulated output rail (such as 5V or 3.3V) for logic chips and sensors.",
            failureSigns = "Running scorching hot with light load, zero output voltage, or passing raw input voltage straight to the output rail.",
            safetyWarning = "Beware of input vs. output pinouts across regulator families—don't guess pin order without checking markings.",
            multimeterCheck = "Carefully measure DC Volts (GND black lead) on VIN and VOUT relative to GND; verify expected output voltage holds steady."
        ),
        ComponentGuideEntity(
            canonicalName = "IC / Controller Chip",
            category = "Integrated Circuit",
            aliases = "ic / controller chip,ic,chip,mcu,controller,u",
            plainEnglishSummary = "Multi-pin integrated circuit housing logic, timing, power control, or microcontroller functions; pin 1 is marked by a dot, notch, or beveled edge.",
            failureSigns = "Pin-hole burn mark, cracked package, extreme localized heat, or dead clock/communication lines.",
            safetyWarning = "Avoid shorting adjacent fine-pitch pins with multimeter probe tips—use fine/pointed tips or test pads.",
            multimeterCheck = "Power OFF: check continuity between VCC and GND pins first to rule out a shorted rail, then inspect power/ground pins carefully."
        ),
        ComponentGuideEntity(
            canonicalName = "Inductor / Ferrite Choke",
            category = "Passive · Magnetic Storage",
            aliases = "inductor,choke,coil,ferrite,l",
            plainEnglishSummary = "Stores energy in a magnetic field and resists rapid current changes in switching converters and EMI filters.",
            failureSigns = "Whining/humming coil noise, cracked ferrite core, scorched winding, or open coil winding.",
            safetyWarning = "Disconnecting an energized inductor can generate voltage spikes—always test unpowered for continuity.",
            multimeterCheck = "Power OFF: set to Continuity/low Ohms. A continuous winding shows near-zero resistance/continuity; OL means an open break in the coil."
        ),
        ComponentGuideEntity(
            canonicalName = "Electromechanical Relay",
            category = "Switching · Coil + Contacts",
            aliases = "relay,k,rl",
            plainEnglishSummary = "Uses a low-voltage control coil to mechanically flip isolated switch contacts (COM, NO, NC) for higher-power loads.",
            failureSigns = "Clicks without passing power (pitted/welded/burned contacts), coil open circuit, or sluggish switching.",
            safetyWarning = "Relay contact terminals often switch AC mains or high-current loads—treat contact pins as potentially live when powered.",
            multimeterCheck = "Power OFF: measure coil resistance across coil pins (~tens to hundreds of Ohms) and check Continuity between COM and NC (unenergized) or NO (energized)."
        ),
        ComponentGuideEntity(
            canonicalName = "Crystal Oscillator",
            category = "Timing · Clock Source",
            aliases = "crystal,oscillator,x,y,xtal",
            plainEnglishSummary = "Piezoelectric quartz component that provides a precise clock frequency for microcontrollers and timing circuits.",
            failureSigns = "Board fails to boot or serial/USB communication drops out due to clock drift or mechanical shock damage.",
            safetyWarning = "Standard multimeter probes load high-frequency crystal nodes and can stall oscillation or slip onto adjacent pins.",
            multimeterCheck = "Power OFF: check continuity to ground on metal cans (if grounded) and inspect solder joints; full frequency verification requires a frequency counter or oscilloscope."
        ),
        ComponentGuideEntity(
            canonicalName = "Connector / Header / Terminal",
            category = "Interconnect",
            aliases = "connector,header,terminal,j,cn",
            plainEnglishSummary = "Pluggable socket, pin header, or screw terminal carrying power, ground, or signals between boards and harnesses.",
            failureSigns = "Loose/wiggling pins, heat discoloration on wire crimps, cold solder joints on the PCB underside, or reversed cable plugs.",
            safetyWarning = "Always unplug power before reseating harnesses or probing tight terminal blocks.",
            multimeterCheck = "Power OFF: wiggle the cable/connector gently while checking Continuity from the wire/pin to its target PCB trace."
        ),
        ComponentGuideEntity(
            canonicalName = "Pushbutton / Tactile Switch",
            category = "Input · Momentary Switch",
            aliases = "switch,button,tact,sw,s",
            plainEnglishSummary = "Momentary contact switch that closes (or opens) a circuit while pressed.",
            failureSigns = "Requires heavy force to register, chatters/bounces erratically, or stays stuck closed.",
            safetyWarning = "Confirm whether the switch sits on a low-voltage logic line or mains line before probing.",
            multimeterCheck = "Power OFF: set to Continuity mode; probe across a pair of pins—it should read open normally and beep steadily while pressed."
        ),
        ComponentGuideEntity(
            canonicalName = "Voltage Rating Marking (V / VDC / VAC)",
            category = "Specification · Insulation Limit",
            aliases = "voltage,v,vdc,vac,kv,25v,12v,5v",
            plainEnglishSummary = "Maximum safe working voltage the component or insulation is rated to handle continuously.",
            failureSigns = "Arcing, breakdown, or early failure when circuit voltage spikes above the component's rating.",
            safetyWarning = "Never replace a component with a lower voltage rating; matching or slightly higher (within fit/circuit limits) is standard practice.",
            multimeterCheck = "Set multimeter to DC Volts (V⎓) or AC Volts (V~) on a range above the expected voltage, black lead to reference/GND, red lead to test point."
        ),
        ComponentGuideEntity(
            canonicalName = "Ground Reference (GND)",
            category = "Reference · Return Path",
            aliases = "gnd,ground,vss,com",
            plainEnglishSummary = "Circuit voltage reference and return path. Note that 'earth ground' and 'circuit GND' aren't always identical on isolated/floating supplies.",
            failureSigns = "Floating or noisy readings when a ground reference wire or trace is broken.",
            safetyWarning = "Never assume a circuit's GND is safe to touch relative to mains earth without verifying isolation first.",
            multimeterCheck = "Connect the black multimeter probe to GND as your reference point, then use the red probe in DC Volts mode to measure rail voltages."
        ),
        ComponentGuideEntity(
            canonicalName = "Power Rail (VCC / VDD / 3V3 / 5V / 12V)",
            category = "Power Distribution",
            aliases = "rail,vcc,vdd,3v3,5v,12v,24v",
            plainEnglishSummary = "Named supply bus feeding power from a regulator or supply rail to downstream components.",
            failureSigns = "Voltage sag under load, missing rail voltage, or near-zero resistance to GND indicating a shorted part on the bus.",
            safetyWarning = "A short on a shared power rail can heat whichever single component on that bus has failed—check for warm spots carefully.",
            multimeterCheck = "First with Power OFF: check resistance/continuity between the rail and GND (should not be a dead 0 Ω short). Then with Power ON: measure DC Volts rail-to-GND."
        ),
        ComponentGuideEntity(
            canonicalName = "PCB Silk-Screen Designator",
            category = "Board Marking · Map",
            aliases = "pcb label,designator,r12,c4,d1,u1,q1,l1,f1",
            plainEnglishSummary = "Printed reference code on the circuit board (R = resistor, C = capacitor, D = diode, Q = transistor, U = IC, L = inductor, F = fuse, J = connector).",
            failureSigns = "Helps you locate the exact part on a schematic or boardview when markings on tiny SMD parts are worn or tiny.",
            safetyWarning = "Silk-screen labels can occasionally be shifted or reused across board revisions—always verify polarity and pinouts.",
            multimeterCheck = "Use the letter prefix to pick the right test mode (Ω for R, Continuity for F/L, Diode for D/Q) and confirm circuit state before probing."
        )
    )
}
