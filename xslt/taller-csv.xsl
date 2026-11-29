<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="text" encoding="UTF-8"/>

    <xsl:template match="/taller">
        <xsl:text>id;matricula;servicio;coste;horas&#10;</xsl:text>
        <xsl:for-each select="reparacion">
            <xsl:value-of select="@id"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(matricula)"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(servicio)"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(coste)"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(horas)"/><xsl:text>&#10;</xsl:text>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>