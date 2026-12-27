# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) é um livro-razão de apotecária botânica offline e uma calculadora de formulação de precisão construída para saboeiros artesanais e fabricantes de velas.

---

## Principais Recursos

### 1. Calculadora de Saponificação (Sabão)
- **Suporte a NaOH, KOH e Soda Dupla**: Formule lotes de processo a frio e a quente com absoluta precisão química.
- **Mais de 85 óleos base**: Banco de dados abrangente de óleos com perfil automático de ácidos graxos.
- **Radar de qualidade de barra de 6 eixos**: Visualize instantaneamente as características da barra (dureza, limpeza, condicionamento, espuma, cremosidade, índice de iodo).
- **Descontos de superfegordura e água**: Relações água-óleo e porcentagens de superfegordura totalmente personalizáveis.

### 2. Estúdio de Formulação de Velas
- **Cálculo de carga de fragrância**: Relações exatas de cera para fragrância ($W = T / (1 + f)$).
- **Dimensionamento multirrecipiente**: Escale pesos de cera e pavio perfeitamente em vários moldes.
- **Guias de temperatura de despejo de cera**: Dados de referência em mais de 14 famílias de cera (soja, abelha, parafina, coco, palma).

### 3. Superpoderes Nativos do Android
- **Widget de contagem regressiva do painel de cura (Glance)**: Monitore contagens regressivas de cura para lotes ativos de sabão e velas diretamente na sua tela inicial.
- **Azulejo de Configurações Rápidas (Quick Settings Tile)**: Inicie instantaneamente cronômetros de lote.
- **Atalhos de Aplicativos**: Inicie rapidamente novas formulações de sabão ou velas a partir do seu inicializador.

### 4. Ferramentas de Negócios e Exportação
- **Livro-razão de COGS de lotes**: Acompanhe custos unitários de óleos, soda, óleos de fragrância e embalagens.
- **Precificação de margem**: Calcule preços de atacado e varejo com margens sugeridas.
- **Exportação**: Exporte fórmulas e registros de lotes para CSV, JSON e cartões de bancada imprimíveis.

### 5. Atelier Pro (Atualização Opcional)
- **Scanner AI SDS / IFRA**: Alimentado por Gemini 2.5 Flash para analisar fichas de segurança de fragrâncias.
- **Folhas INCI de Estúdio com Marca**: Gere folhas profissionais de formulação em PDF.
- **Sincronização Multidispositivo**: Backup seguro na nuvem via Firebase Firestore.

---

## Privacidade e Garantia Offline
- **100% Offline**: Cálculos principais e livro-razão de lotes não requerem conexão com a internet.
- **Zero Anúncios**: Espaço de trabalho artesanal limpo e sem distrações.
- **Sem Login Obrigatório**: Use instantaneamente sem barreiras de cadastro de conta.

---

## Compilando a partir do Código Fonte

```bash
# Clone ou abra o repositório em D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Licença
Licenciado sob a **Licença Apache 2.0**. Desenvolvido por **Northfield Software LTD**.
