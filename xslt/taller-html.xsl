<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/taller">
        <html>
            <head>
                <meta charset="UTF-8"/>
                <title>Reparaciones del taller</title>
                <style>
                    table { border-collapse: collapse; width: 100%; font-family: sans-serif; }
                    th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
                    .coste-alto { background-color: #ffd6d6; color: #900; font-weight: bold; }
                </style>
            </head>
            <body>
                <h1>Parte de reparaciones (fecha: <xsl:value-of select="@fecha"/>)</h1>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Matrícula</th>
                            <th>Servicio</th>
                            <th>Coste (€)</th>
                            <th>Horas</th>
                        </tr>
                    </thead>
                    <tbody>
                        <xsl:for-each select="reparacion">
                            <xsl:sort select="matricula" data-type="text" order="ascending"/>
                            <tr>
                                <td><xsl:value-of select="@id"/></td>
                                <td><xsl:value-of select="matricula"/></td>
                                <td><xsl:value-of select="servicio"/></td>
                                <td>
                                    <xsl:if test="number(coste) &gt; 300">
                                        <xsl:attribute name="class">coste-alto</xsl:attribute>
                                    </xsl:if>
                                    <xsl:value-of select="format-number(coste, '0.00')"/>
                                </td>
                                <td><xsl:value-of select="horas"/></td>
                            </tr>
                        </xsl:for-each>
                    </tbody>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>