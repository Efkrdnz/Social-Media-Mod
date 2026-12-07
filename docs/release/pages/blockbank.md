<!--
Name: BlockBank
Summary: Online banking for BlockPhone: an emerald bank account, ATMs, sending money to other players, and paying villagers by putting your phone in the trade slot.
Categories: Economy, Utility
Environment: client and server required
-->

# BlockBank

![Paying in at the ATM](media/B1.gif)

**Your emeralds, on your phone.** Pay emeralds into an ATM, check your balance and every payment in the **Bank** app, send money to friends, and pay villagers with your phone like a contactless card.

**Needs:** [BlockPhone](<link: BlockPhone>) and [Fabric API](https://modrinth.com/mod/fabric-api).

---

## ATM

Place an ATM and right-click it to pay emeralds in (emerald blocks count as 9) or take them out.

## Send money

![Sending money](media/B2.gif)

Pick any player who has joined the world, online or not, type an amount and a note. They get a notification on their phone.

## Pay villagers by phone

![Paying a villager](media/B3.gif)

Put your phone in the emerald slot of a villager's trade screen. If you have enough in the bank, the trade appears. Shift-click to keep buying until the money runs out.

## Bank app

Your balance and every payment, newest first, updated live. On the phone in hand it shows your balance and latest payments.

---

## Crafting

**ATM**: a row of iron ingots on top; glass pane, emerald, glass pane in the middle; iron ingot, redstone, iron ingot at the bottom.

## For server owners

BlockBank must be on the server too. Accounts are saved in the world (`data/blockbank.dat`).

- `/bank balance` for everyone.
- Operators: `/bank balance <player>`, `/bank add|take|set <players> <amount>`.

## More add-ons

- **[BlockCasino](<link: BlockCasino>)**: play blackjack and roulette with your bank money.
- Also: [BlockSocial](<link: BlockSocial>), [BlockTech](<link: BlockTech>).
