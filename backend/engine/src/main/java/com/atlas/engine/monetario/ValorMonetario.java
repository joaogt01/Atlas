package com.atlas.engine.monetario;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Valor monetário de escala fixa.
 *
 * <p>Todo valor é armazenado como um {@link BigInteger} em escala fixa de 10⁻¹² (12 casas
 * decimais), ou seja, o inteiro armazenado equivale a {@code valor * 10^12}.
 *
 * <p>Usa-se {@link BigInteger} em vez de {@code long} porque, com escala 10¹², a multiplicação
 * intermediária de valores reais de financiamento estoura facilmente o {@code long}.
 */
public final class ValorMonetario {

    /** Quantidade de casas decimais armazenadas. */
    private static final int ESCALA = 12;

    /** Fator de escala: 10^12. */
    private static final BigInteger FATOR_ESCALA = BigInteger.TEN.pow(ESCALA);

    /** Fator para converter o inteiro interno em centavos: 10^10 (12 - 2 casas). */
    private static final BigInteger FATOR_CENTAVOS = BigInteger.TEN.pow(ESCALA - 2);

    /** Valor armazenado, em escala 10^12. */
    private final BigInteger valor;

    private ValorMonetario(BigInteger valor) {
        this.valor = valor;
    }

    /**
     * Cria um valor a partir de unidades inteiras (ex.: reais).
     */
    public static ValorMonetario deUnidades(long unidades) {
        return new ValorMonetario(BigInteger.valueOf(unidades).multiply(FATOR_ESCALA));
    }

    /**
     * Cria um valor a partir de centavos inteiros.
     */
    public static ValorMonetario deCentavos(long centavos) {
        return new ValorMonetario(BigInteger.valueOf(centavos).multiply(FATOR_CENTAVOS));
    }

    /**
     * Cria um valor a partir de um texto decimal.
     * Aceita tanto o formato brasileiro ("1.234,56") quanto o formato com ponto decimal ("1234.56").
     */
    public static ValorMonetario deTexto(String texto) {
        Objects.requireNonNull(texto, "texto do valor não pode ser nulo");

        String normalizado = texto.trim();
        if (normalizado.contains(",")) {
            // Formato brasileiro: o ponto é separador de milhar e a vírgula é o separador decimal.
            normalizado = normalizado.replace(".", "").replace(",", ".");
        }

        BigDecimal decimal;
        try {
            decimal = new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("valor monetário inválido: " + texto, e);
        }

        BigDecimal comEscala = decimal.setScale(ESCALA, RoundingMode.HALF_UP);
        return new ValorMonetario(comEscala.unscaledValue());
    }

    /**
     * Retorna o valor zero.
     */
    public static ValorMonetario zero() {
        return new ValorMonetario(BigInteger.ZERO);
    }

    /**
     * Soma este valor a outro.
     */
    public ValorMonetario somar(ValorMonetario outro) {
        Objects.requireNonNull(outro, "operando não pode ser nulo");
        return new ValorMonetario(this.valor.add(outro.valor));
    }

    /**
     * Subtrai outro valor deste.
     */
    public ValorMonetario subtrair(ValorMonetario outro) {
        Objects.requireNonNull(outro, "operando não pode ser nulo");
        return new ValorMonetario(this.valor.subtract(outro.valor));
    }

    /**
     * Multiplica este valor por um fator inteiro.
     */
    public ValorMonetario multiplicar(long fator) {
        return new ValorMonetario(this.valor.multiply(BigInteger.valueOf(fator)));
    }

    /**
     * Multiplica este valor por outro valor, ajustando a escala de volta para 10⁻¹².
     * O resultado é arredondado com HALF_UP.
     */
    public ValorMonetario multiplicar(ValorMonetario outro) {
        Objects.requireNonNull(outro, "operando não pode ser nulo");
        // (a * 10^12) * (b * 10^12) = (a * b) * 10^24 -> dividir por 10^12 para voltar à escala 10^12
        BigInteger produto = this.valor.multiply(outro.valor);
        BigInteger resultado = new BigDecimal(produto)
                .divide(new BigDecimal(FATOR_ESCALA), 0, RoundingMode.HALF_UP)
                .toBigIntegerExact();
        return new ValorMonetario(resultado);
    }

    /**
     * Divide este valor por um divisor inteiro, com arredondamento explícito para 10⁻¹².
     */
    public ValorMonetario dividir(long divisor) {
        if (divisor == 0) {
            throw new ArithmeticException("divisão por zero");
        }
        BigInteger resultado = new BigDecimal(this.valor)
                .divide(BigDecimal.valueOf(divisor), 0, RoundingMode.HALF_UP)
                .toBigIntegerExact();
        return new ValorMonetario(resultado);
    }

    /**
     * Retorna o valor negado.
     */
    public ValorMonetario negar() {
        return new ValorMonetario(this.valor.negate());
    }

    /**
     * Compara este valor com outro.
     * Retorna um número negativo se este for menor, zero se forem iguais e positivo se for maior.
     */
    public int compararCom(ValorMonetario outro) {
        Objects.requireNonNull(outro, "operando não pode ser nulo");
        return this.valor.compareTo(outro.valor);
    }

    /** Verifica se este valor é positivo. */
    public boolean ehPositivo() {
        return this.valor.signum() > 0;
    }

    /** Verifica se este valor é negativo. */
    public boolean ehNegativo() {
        return this.valor.signum() < 0;
    }

    /** Verifica se este valor é zero. */
    public boolean ehZero() {
        return this.valor.signum() == 0;
    }

    /**
     * Retorna o valor em centavos inteiros, arredondado com HALF_UP.
     */
    public long paraCentavos() {
        BigInteger centavos = new BigDecimal(this.valor)
                .divide(new BigDecimal(FATOR_CENTAVOS), 0, RoundingMode.HALF_UP)
                .toBigIntegerExact();
        return centavos.longValueExact();
    }

    /**
     * Retorna o valor em unidades inteiras, truncando as casas decimais.
     */
    public long paraUnidades() {
        return this.valor.divide(FATOR_ESCALA).longValueExact();
    }

    /**
     * Formata o valor para exibição com duas casas decimais (ex.: "1234,56").
     */
    @Override
    public String toString() {
        BigDecimal reais = new BigDecimal(this.valor)
                .movePointLeft(ESCALA)
                .setScale(2, RoundingMode.HALF_UP);
        return reais.toPlainString().replace(".", ",");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ValorMonetario)) {
            return false;
        }
        ValorMonetario outro = (ValorMonetario) o;
        return Objects.equals(this.valor, outro.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.valor);
    }

    /**
     * Retorna o inteiro interno em escala 10⁻¹² (apenas para uso interno do motor).
     */
    BigInteger valorInterno() {
        return this.valor;
    }
}
