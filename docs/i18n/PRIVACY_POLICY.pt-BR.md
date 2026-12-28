# Política de Privacidade — GrainSpec

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** support@northfieldsoftware.co.uk  
**URL da Política Pública:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Dados Locais Offline
O GrainSpec opera offline por padrão, sem exigir contas ou logins. Seus registros de lotes de madeira, leituras de umidade e preferências são armazenados localmente em seu dispositivo via Android Room e Jetpack DataStore.

## 2. Inspeção por Câmera e Fotos
A permissão de câmera (`android.permission.CAMERA`) é usada exclusivamente na tela da Lupa Macro 10x para visualização de topo ao vivo. Imagens selecionadas ou compartilhadas via Share Target permanecem no seu dispositivo, a menos que você ative explicitamente uma inspeção fotográfica Pro com IA Gemini.

## 3. Sincronização em Nuvem e IA (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic):** Ao tocar em **Inspecionar Topo** como usuário Pro ativo, a imagem selecionada e o prompt macroscópico são transmitidos com segurança para o Google Firebase AI Logic para retornar a análise de espécies e defeitos.
- **Google Sign-In e Cloud Firestore:** O backup opcional de oficina usa o Google Credential Manager e o Firebase Auth isolado (`grain-spec-6x5bc`) para sincronizar apenas seus lotes salvos em nosso banco de dados dedicado (`grain-spec`). Você pode sair ou excluir dados locais a qualquer momento.

## 4. Faturamento e Anúncios
O GrainSpec contém **zero SDKs de anúncios de terceiros**. Assinaturas e compras vitalícias são processadas estritamente pelo Google Play Billing.

## 5. Exclusão de Dados e Contato
Para solicitar a exclusão de registros de backup em nuvem, envie um e-mail para `support@northfieldsoftware.co.uk` com o e-mail da sua conta ou saia e remova os registros sincronizados em Configurações.