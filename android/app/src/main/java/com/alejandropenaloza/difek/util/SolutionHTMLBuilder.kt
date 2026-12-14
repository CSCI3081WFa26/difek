package com.alejandropenaloza.difek.util

import com.alejandropenaloza.difek.model.Solution

/**
 * Constructs HTML documents for displaying mathematical
 * solutions using the locally bundled KaTeX library.
 *
 * This utility is independent of the Android framework.
 */
object SolutionHTMLBuilder {

    /**
     * Constructs a complete HTML document for a solution.
     */
    fun build(solution: Solution): String {
        val equation = renderMath(solution.equation)

        val steps = solution.steps.joinToString("\n") { step ->
            if (MathRenderer.isMathExpression(step)) {
                renderMath(step)
            } else {
                renderText(step)
            }
        }

        val result = renderMath(solution.result)

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport"
                      content="width=device-width, initial-scale=1.0">

                <link rel="stylesheet"
                      href="katex/katex.min.css">

                <script src="katex/katex.min.js"></script>

                <style>
                    body {
                        margin: 0;
                        padding: 4px;
                        background: #1A222D;
                        color: #F1F5F9;
                        font-family: sans-serif;
                        font-size: 15px;
                        line-height: 1.6;
                    }

                    .equation {
                        color: #D3F4EE;
                        margin-bottom: 20px;
                        padding-bottom: 12px;
                        border-bottom: 1px solid #334155;
                    }

                    .step-text {
                        color: #94A3B8;
                        margin: 14px 0 6px;
                    }

                    .math {
                        overflow-x: auto;
                        overflow-y: hidden;
                        padding: 4px 0;
                    }

                    .katex-display {
                        margin: 0.5em 0;
                    }

                    .katex {
                        font-size: 1.1em;
                    }

                    .result {
                        margin-top: 24px;
                        padding: 12px;
                        background: #0F3D3A;
                        border: 1px solid #334155;
                        border-radius: 12px;
                        color: #D3F4EE;
                    }

                    .result-title {
                        margin: 0 0 8px;
                        font-size: 14px;
                        font-weight: 600;
                    }
                </style>
            </head>

            <body>
                <section class="equation">
                    $equation
                </section>

                <section class="steps">
                    $steps
                </section>

                <section class="result">
                    <p class="result-title">General solution</p>
                    $result
                </section>

                <script>
                    document.querySelectorAll(".math").forEach(
                        function(element) {
                            const latex = element.textContent;

                            try {
                                katex.render(latex, element, {
                                    displayMode: true,
                                    throwOnError: true,
                                    trust: false
                                });
                            } catch (error) {
                                element.textContent = latex;
                            }
                        }
                    );
                </script>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Converts an expression to LaTeX and places it
     * inside a mathematical HTML element.
     */
    private fun renderMath(expression: String): String {
        val latex = MathRenderer.toLatex(expression)

        return """<div class="math">${escapeHtml(latex)}</div>"""
    }

    /**
     * Constructs an explanatory text element.
     */
    private fun renderText(text: String): String {
        return """<p class="step-text">${escapeHtml(text)}</p>"""
    }

    /**
     * Escapes characters that have special meaning in HTML.
     */
    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}
