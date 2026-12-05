// Accent template: one column, coloured section titles with a rule under each. Every value comes from data.json
// and is printed as text. No package is imported and nothing is fetched from the network.
#let data = json("data.json")
#let accent = rgb("#1F4E79")

#set page(paper: "us-letter", margin: (x: 0.75in, y: 0.7in))
#set text(font: "Noto Sans", size: 10.5pt, fill: black, lang: "en")
#set par(leading: 0.6em, justify: false)
#set list(indent: 0.4em, body-indent: 0.5em)

// Section title as one block: the rule is the block's bottom stroke, so it sits directly under the title text.
// The block stays with the content that follows it (sticky), so a title is never left alone at a page bottom.
#let section-title(title) = block(
  above: 1.4em,
  below: 0.7em,
  width: 100%,
  inset: (bottom: 3pt),
  stroke: (bottom: 0.6pt + accent),
  sticky: true,
  text(size: 11.5pt, weight: "bold", fill: accent, title),
)

#if data.name != "" [
  #text(size: 20pt, weight: "bold", fill: accent)[#data.name]
  #linebreak()
]
#if data.headline != "" [
  #data.headline
  #linebreak()
]
#if data.contactLine != "" [
  #data.contactLine
]
#if data.skillLine != "" [
  #section-title[Skills]
  #data.skillLine
]
#if data.sections.len() > 0 [
  #section-title[Experience]
  #for entry in data.sections [
    // Each job is its own breakable block, so a job can split across pages but gets space above it.
    #block(above: 1.1em)[
      #if entry.heading != "" [
        #text(weight: "bold")[#entry.heading]
        #linebreak()
      ]
      #if entry.period != "" [
        #entry.period
        #linebreak()
      ]
      #for bullet in entry.lines [
        - #bullet
      ]
    ]
  ]
]
