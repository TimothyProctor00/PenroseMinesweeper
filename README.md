# PenroseMinesweeper

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This is a variant on Minesweeper that plays on randomly generated quasiperiodic tiling patterns instead of a square grid. To generate the tiling patterns, the game uses the "multigrid" method discovered by mathematician Nicolaas Govert de Bruijn. A really good explanation of how the method works that I highly recommend reading can be found in the README file of a similar open-source project by Aatish Bhatia [here](https://github.com/aatishb/patterncollider#readme). 

I started working on this over the summer as a personal project to help improve and maintain my programming skills alongside taking classes at UMGC to finish my bachelor's degree. For this reason, this program is mostly programmed by hand with minimal usage of AI to implement logging and write comments.

This project is still a work in progress and has a little bit to go before I would consider it finished. If you manage to get the program to compile and run, a complete game of Minesweeper should be playable in the game's current state; however, you may find that for a few tilesets this may be really difficult to do due to a few problems I'm currently working to fix. I would recommend avoiding tilesets with extremely "narrow" quadrilateral tiles. If the color palette of a tileset is hard on the eyes or makes it difficult to differentiate tiles, there is an option in the pause menu (witch can be accessed with ESC) to randomly generate a new color palette.

<img width="1918" height="1036" alt="PolySweeperImage1" src="https://github.com/user-attachments/assets/8985c2a0-e7e2-432a-9c16-dc2dc98d1fd2" />
<img width="1920" height="1031" alt="PolySweeperImage2" src="https://github.com/user-attachments/assets/2114ebd8-7e04-44fd-b9ea-3a72601f463f" />
<img width="1919" height="1037" alt="PolySweeperImage3" src="https://github.com/user-attachments/assets/8c5ab955-6bc1-49c8-a6ae-86cbc80cdc2b" />

# Credit

Credit to an open-source web application created by Aatish Bhatia called [Pattern Collider](https://aatishb.com/patterncollider/?symmetry=11&pattern=0). The website and the README.md file in the [Github repo](https://github.com/aatishb/patterncollider#readme) for the application were massively helpful for me when doing research for this project.
Although my original idea to do this project was inspired by a [Veritasium video](https://www.youtube.com/watch?v=48sCx-wBs34&t=432s) on YouTube, I would consider this project to be largely based on Pattern Collider due to the fact I use the same method for generating tilings in this project that is used in Pattern Collider. My implementation of the multigrid method is a little bit different, though.
