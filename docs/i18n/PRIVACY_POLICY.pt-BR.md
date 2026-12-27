# Política de Privacidade — SaponiLab

**Data de vigência:** 27 de dezembro de 2026  
**Aplicativo:** SaponiLab (`com.northfield.saponilab`)  
**Desenvolvedor:** Northfield Software LTD  
**Endereço registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de contato:** maanindersinghsidhu@gmail.com

---

## 1. Arquitetura Offline-First

O SaponiLab foi concebido como um livro-razão de formulação botânica offline para sabões e velas. Todos os principais recursos—incluindo cálculos de soda para saponificação (NaOH, KOH, híbridos de soda dupla), perfil de ácidos graxos de 86 óleos, dimensionamento de carga de fragrância para velas, contagens regressivas do painel de cura, cálculos de COGS unitários, widgets de tela inicial Glance, backups em CSV/JSON e cartões de bancada imprimíveis—operam localmente no seu dispositivo Android, sem exigir conexão com a internet ou conta de usuário.

## 2. Dados Armazenados Localmente no seu Dispositivo

Por padrão, suas formulações salvas, especificações personalizadas de óleos/ceras, datas de início de cura e preferências de estúdio (nome da marca do estúdio, unidades de massa/temperatura, símbolo de moeda e configurações de tema) são armazenadas exclusivamente no armazenamento local do Android (banco de dados SQLite do Room e Jetpack DataStore) dentro do sandbox privado do SaponiLab.

- **Zero SDKs de Publicidade:** O SaponiLab não contém redes de anúncios de terceiros ou rastreadores comportamentais.
- **Zero Venda de Dados:** A Northfield Software LTD nunca vende, aluga ou compartilha suas formulações ou informações pessoais com corretores de dados.

## 3. Scanner Opcional de Documentos IA SDS e IFRA (Atelier Pro)

Se você desbloquear o **Atelier Pro** e optar por analisar uma Ficha de Dados de Segurança (SDS) de fornecedor, extrato de certificado IFRA ou fatura de ingredientes:

- **Seleção de Fotos sem Permissões Amplas:** O SaponiLab utiliza o seletor de fotos do sistema Android (`PickVisualMedia`), garantindo que o aplicativo nunca solicite acesso amplo à sua galeria de fotos ou armazenamento da câmera.
- **Processamento Efêmero:** Apenas o trecho de texto específico ou a foto do documento que você enviar explicitamente é transmitido via TLS para o **Firebase AI Logic (Gemini 2.5 Flash)** estritamente para extrair campos estruturados de segurança de formulação (carga máxima segura para a pele, carga para velas, ponto de fulgor e custo unitário). O SaponiLab não retém imagens SDS enviadas em servidores externos.

## 4. Backup Opcional na Nuvem e Sincronização Multidispositivo (Atelier Pro)

A sincronização na nuvem é estritamente **opcional**:

- Se você escolher **Entrar com o Google** via Gerenciador de Credenciais do Android, o SaponiLab autentica sua conta através do **Firebase Authentication** usando um locatário isolado de Identity Platform (`saponi-lab-4km8q`).
- Quando você toca em **Backup na nuvem**, seus registros de lotes salvos são criptografados em trânsito (HTTPS/TLS) e armazenados sob o seu ID de usuário autenticado (`users/{uid}/batches`) em um banco de dados isolado do Cloud Firestore (`saponi-lab`).
- Você pode sair a qualquer momento em **Atelier Pro -> Sincronização opcional de estúdio na nuvem** ou solicitar a exclusão permanente dos registros sincronizados na nuvem enviando um e-mail para `maanindersinghsidhu@gmail.com`.

## 5. Faturamento do Google Play

Assinaturas opcionais do **Atelier Pro** e compras vitalícias são processadas diretamente pelo **Google Play Billing**. A Northfield Software LTD nunca recebe ou armazena os números do seu cartão de crédito, detalhes bancários ou credenciais de pagamento.

## 6. Seus Direitos e Exclusão de Dados

- **Dados Locais:** Você pode excluir lotes salvos individuais dentro do espaço de trabalho de Cura e COGS ou apagar todos os dados locais do aplicativo a qualquer momento através de **Configurações do Android -> Aplicativos -> SaponiLab -> Armazenamento -> Limpar dados** (ou desinstalando o aplicativo).
- **Dados na Nuvem e Consultas:** Para solicitar acesso ou exclusão de dados de backup opcionais na nuvem, ou para qualquer dúvida de privacidade sob o UK GDPR / EU GDPR / CCPA, entre em contato com a **Northfield Software LTD** em `maanindersinghsidhu@gmail.com`.
