# ⏳ TubeTimer

Um aplicativo Android de sobreposição (Overlay) minimalista e flutuante, criado para resolver um problema real: a preguiça de configurar temporizadores de suspensão na hora de dormir. 

O TubeTimer roda sobre qualquer aplicativo (YouTube, Netflix, Spotify, YT Music) e, ao fim da contagem regressiva, emite um comando universal de interrupção de mídia, pausando o que estiver tocando e permitindo que a tela do dispositivo desligue naturalmente.

## ✨ Funcionalidades

*   **Menu Flutuante e Retrátil:** Ícone de engrenagem discreto que se expande em uma "gaveta" horizontal com opções de tempo (15m, 30m, 45m).
*   **Universal:** Pausa qualquer player do sistema simulando um evento nativo de fone de ouvido Bluetooth (`KEYCODE_MEDIA_PAUSE`).
*   **Modo Fantasma (Ghost Mode):** Após 4 segundos de inatividade, o botão flutuante reduz sua opacidade para não atrapalhar a visualização de vídeos.
*   **Lixeira Interativa:** Para fechar o app, basta arrastar a engrenagem pela tela. Uma lixeira inteligente aparece no rodapé com animação de expansão ao detectar a aproximação.
*   **Notificação Nativa:** Contagem regressiva suave integrada à barra de notificações do Android, utilizando a API de Cronômetro do sistema, com atalho direto para cancelar o timer.
*   **Responsivo:** A lógica do arrasto recalcula as dimensões em tempo real, funcionando perfeitamente tanto com o celular em pé (Portrait) quanto deitado (Landscape).

## 🛠️ Tecnologias Utilizadas

*   **Linguagem:** Java
*   **Interface:** XML (Views Clássicas)
*   **APIs Principais:** `WindowManager` (System Alert Window), `AudioManager`, `CountDownTimer`, `NotificationManager`.
*   **Compatibilidade:** Android 7.0 (Nougat / API 24) ou superior.

## 🚀 Como testar no seu celular

1. Baixe o arquivo `.apk` na aba de **Releases** aqui do GitHub.
2. Transfira para o seu dispositivo Android.
3. Permita a instalação de fontes desconhecidas no seu sistema.
4. Ao abrir pela primeira vez, conceda a permissão de **Sobreposição (Desenhar sobre outros apps)** e de **Notificações**.
5. Abra o seu aplicativo de mídia favorito, puxe a gaveta da engrenagem flutuante, escolha o tempo e bom sono!

---
*Desenvolvido com ☕ e foco em utilidade por Paulo.*
