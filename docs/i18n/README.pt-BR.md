# GrainSpec — ID de Madeiras, Movimento EMC e Bancada de Defeitos

**GrainSpec** (`com.northfield.grainspec`) é um xilário de anatomia de madeira 100% offline, lupa macro de câmera 10x, simulador de movimento sazonal por Teor de Umidade de Equilíbrio (EMC%) e caderno de triagem de defeitos para marceneiros, luthieres e carpinteiros.

## Principais Recursos
- **Lupa Macro 10x com Lanterna e Compartilhamento Android:** Retícula calibrada com régua milimétrica, ampliação digital de 1x a 10x e inspeção via Share Target.
- **Xilário Offline de 85+ Espécies:** Filtre madeiras duras e macias por porosidade anular ou difusa, raios medulares, tiloses, origem, dureza Janka, gravidade específica e alertas de poeira.
- **Simulador Interativo de Poros e Movimento Sazonal:** Ajuste os controles de EMC e largura da tábua para prever expansão tangencial, radial e rift em milímetros ou polegadas.
- **Triagem de Defeitos e Registro de Lotes:** Diagnostique rachaduras, empenamentos, furos de insetos e registre lotes de oficina exportando CSV seguro ou JSON.
- **GrainSpec Pro (Opcional):** Desbloqueia identificação fotográfica com IA Gemini 2.5 Flash, fichas PDF de especificação para clientes e backup em nuvem com Google Sign-In e Cloud Firestore.

## Privacidade e Garantia Offline
- Sem anúncios e sem telas de login obrigatórias.
- O xilário, a calculadora EMC, o atlas de defeitos e o registro operam 100% offline.

## Compilar a partir do Código-Fonte
```bash
./gradlew assembleDebug testDebugUnitTest
```