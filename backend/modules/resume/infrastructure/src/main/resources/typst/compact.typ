// Compact template: one column, smaller type and tighter spacing so that more lines fit on one page. Every value comes
// from data.json and is printed as text. No package is imported and nothing is fetched from the network.
#let data = json("data.json")

#set page(paper: "us-letter", margin: (x: 0.6in, y: 0.5in))
#set text(font: "Noto Sans", size: 9.5pt, fill: black, lang: "en")
#set par(leading: 0.45em, spacing: 0.5em, justify: false)
#set list(indent: 0.3em, body-indent: 0.4em, spacing: 0.3em)

// Section title as one block with space above and below; sticky keeps it with the content that follows.
#let section-title(title) = block(
  above: 1em,
  below: 0.5em,
  width: 100%,
  sticky: true,
  text(size: 10.5pt, weight: "bold", title),
)

#if data.name != "" [
  #text(size: 16pt, weight: "bold")[#data.name]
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
    #block(above: 0.9em)[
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
