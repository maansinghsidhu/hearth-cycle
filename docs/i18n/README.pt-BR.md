# HearthCycle

**Cronograma de manutenção sazonal, temporizadores de vida útil para HVAC e ânodos, e pasta de números de série — construído offline para proprietários.**

## Principales Recursos
- **Almanaque de Cuidado Sazonal e Zonas de Sistemas:** Acompanhe a manutenção de Primavera, Verão, Outono e Inverno em Clima e Ar, Encanamento e Água, Telhado e Exterior, e Elétrica e Segurança.
- **Notificações de Manutenção Acionáveis:** Lembretes incluem especificações exatas de filtros e consumíveis (ex. `16x25x1 MERV 11`) com botões de **Concluir** e **Adiar 7d** diretamente na barra de notificações.
- **Medidores de Vida Útil Restante (RUL):** Monitore a idade dos equipamentos e o ano estimado de substituição para seu aquecedor, ânodo do boiler, telhado e bomba de poço.
- **Pasta de Especificações e Portabilidade CSV/JSON:** Salve números de modelo, números de série, notas de garantia e exporte backups portáteis em CSV ou JSON a qualquer momento sem amarras.
- **Widget de Tela Inicial Jetpack Glance:** Visualize suas próximas 3 tarefas domésticas diretamente na tela inicial do seu Android.
- **HearthCycle Pro (Opcional):** Desbloqueie o scanner OCR de placas com a câmera e Gemini 2.5 Flash, sincronização em nuvem multipropriedade, dossiês de serviço residencial em PDF para compradores/revenda e previsão CapEx de 10 anos.

## Garantia de Privacidade
- O rastreamento de manutenção principal, medidores de vida útil, lembretes e exportações CSV/JSON funcionam **100% offline** com zero anúncios e zero cadastro obrigatório.
- O login opcional com Google e a sincronização em nuvem do Firebase são estritamente opcionais nas Configurações.

## Compilar a partir do Código Fonte
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Licença
Licença Apache 2.0 — Northfield Software LTD (`maanindersinghsidhu@gmail.com`).
