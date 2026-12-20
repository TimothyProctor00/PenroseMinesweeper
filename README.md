# PenroseMinesweeper

This is a variant on Minesweeper that plays on randomly generated quasiperiodic tiling patterns instead of a square grid. To generate the tiling patterns, the game uses the "multigrid" method discovered by mathematician Nicolaas Govert de Bruijn. A really good explanation of how the method works that I highly recommend reading can be found in the README file of another similar open-source project by Aatish Bhatia [here](https://github.com/aatishb/patterncollider#readme). 

<img width="702" height="662" alt="ps2" src="https://github.com/user-attachments/assets/b4ec0028-d001-469a-be75-9633ae8d1f3b" />

This project was made in Java using libGDX, which is a library that provides useful tools for making games in Java.

I started working on this over the summer as a personal project to help improve and maintain my programming skills alongside taking classes at UMGC to finish my bachelor's degree. For this reason, this program is mostly programmed by hand with minimal usage of AI to implement logging and write comments.

This project is still a work in progress and has a while to go before I would consider it finished. If you manage to get the program to compile and run, a complete game of Minesweeper should be playable in the game's current state; however, you may find that for a few tilesets this may be more difficult to do than others. If the color palette of a tileset is hard on the eyes or makes it difficult to differentiate tiles, there is an option in the pause menu (which can be accessed with ESC) to randomly generate a new color palette.

<img width="702" height="662" alt="ps3" src="https://github.com/user-attachments/assets/8e5806d4-0861-43c7-b68c-ffc43a4b10fe" />

# Controls

Sweep tile: left click

Flag tile: right click

Move camera: click and drag

Zoom in/out: scroll wheel

pause menu: escape

<img width="702" height="662" alt="ps4" src="https://github.com/user-attachments/assets/cfb65a2b-0236-4a8e-b8d9-112ffe7f916e" />

# Credit

I want to give Credit to an open-source web application created by Aatish Bhatia called [Pattern Collider](https://aatishb.com/patterncollider/?symmetry=11&pattern=0). The website and the README.md file in the [Github repo](https://github.com/aatishb/patterncollider#readme) for the application were massively helpful for me when I was doing research for this project.

