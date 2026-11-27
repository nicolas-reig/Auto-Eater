Auto Eater Mod
=================
This is a simple client mod to stop worrying about eating all the time, selecting the food and eating. It detects whenever the foodbar falls below a certain threshold, selects food in your hotbar, and starts eating, and selects back the slot you had. You can add items to a blacklist to prevent eating unwanted items.

# Features
- Killswitch with hotkey:   

	Lets you turn Auto Eater on or off instantly by pressing `,` without opening the config screen. Useful when you want full manual control for combat, building, or other precise actions.    
	   
- Customizable Food Blacklist:    

	Prevents specific foods from being eaten automatically. This is useful for rare, valuable, or dangerous foods like golden apples or suspicious stew.

- Auto hunger threshold:   

	Fixed thresholds show how many hunger points are still filled when eating starts. Set Hunger Threshold to `19` to eat after the first point is lost. The slider tooltip previews the hunger bar at the trigger.

	In `Auto (min)` the threshold uses the least nutritious available food, and in `Auto (max)` it uses the most nutritious food.

- Health-triggered refills

	Taking damage at or below your Health Threshold queues a refill if hunger is below 18/20. Auto Eater takes as many bites as needed to reach at least 18/20, where vanilla natural regeneration can start. The default is 10 HP (five hearts). Set it to Off to disable health-triggered refills.

- Return to previous selected slot when done:  

	After auto-eating, the mod switches you back to the hotbar slot you were using before it started.

- Auto Eating cancelation with cooldown:

	Auto-eating can be canceled by scrolling away or by pressing left click, and the mod then stays inactive for a configurable amount of time. Damage also pauses ordinary hunger-triggered eating. Eat Through Damage is on by default and lets health-triggered refills run through damage. Manually interrupted health refills can resume after the cancel cooldown.

- Include Inventory:   

	If no food is available in the hotbar, auto-eater will search through your inventory and pull out food to your last hotbar slot, and auto-eat it.

      

#### Want to see a feature implemented? Please make a [feaure request](https://github.com/nicolas-reig/Auto-Eater/issues/new?labels=feature%20request).

# Config
Configurations are available through the mod menu.
<img src="[https://cdn.modrinth.com/data/KrZvaFgG/images/3b46ef733c590e0eb45fb8e2a24f28f107756042.png](https://media.forgecdn.net/attachments/2285/798/captura-de-pantalla-2026-11-27-a-las-12-21-30-png.png)">

<h1><span style="color:#d73a49;">Server Warning</span></h1>
<b>Some servers use plugins that turn your inventory into a UI (for example shops, menus, or other item-based interfaces).  
In those cases, Auto-Eater can mistakenly try to eat UI items or interfere with menu interactions.  
On large servers that use that tipe of interfaces (e.g. Hypixel), it is recommended to turn Auto-Eaeter off while using those plugin/UIs.</b>

<br>

# [Download](https://modrinth.com/mod/auto-eater/versions)
