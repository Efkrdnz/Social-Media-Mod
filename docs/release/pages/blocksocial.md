<!--
Name: BlockSocial
Summary: Blockgram, Messages and BlockWeb for BlockPhone: post photos, chat, send voice notes and photos, call your friends and build little websites. Everything is saved in your world.
Categories: Social, Utility
Environment: client and server required
-->

# BlockSocial

![Posting on Blockgram](media/S1.gif)

**Social media for your Minecraft world.** Post the photos you take, like and comment on your friends' posts, text and call them, and make little websites for your shop or base. There are no accounts and no outside servers. Everything lives in the world save, so it works in single player, on LAN and on any server.

**Needs:** [BlockPhone](<link: BlockPhone>) and [Fabric API](https://modrinth.com/mod/fabric-api).

---

## Blockgram

Post a photo from your phone's Gallery with a caption. Coordinates and seed stay private unless you tick them. Like, comment, follow players, and read a feed of just the people you follow. Every player has a profile with a bio.

![Following a friend](media/S6.gif)

## Messages

![Texting and sending a photo](media/S2.gif)

Write to anyone who has joined the world, online or not. New messages pop up as notifications and show as a badge on the app.

- **Photos**: send a photo or screenshot with a caption. Only the two of you can see it, and you can save it to your own Gallery.
- **Voice messages**: hold the mic, talk, let go. Slide away to cancel.

![A voice message](media/S3.gif)

## Calls

![Calling a friend](media/S4.gif)

Call a friend who has their phone on them. Their phone rings with their ringtone, and players nearby hear it too. Answer with one key, mute, and keep talking while you play; a green bar shows the call is on. Call audio goes only to the other player and is never saved.

**Video calls**, FaceTime style: their camera fills your phone and yours sits in the corner. Flip to your back camera to show them around, or put the phone down and keep playing while you talk: the call stays on the phone in your hand.

![A video call, shrunk to a window while you play](media/S7.gif)

## BlockWeb

![Making a website](media/S5.gif)

A small web inside your world. Pick an address like `shop.block`, a title and a colour, and write pages one line at a time: headings, text, lists, quotes, pictures from your Gallery and buttons that link to other pages and sites. Browse every site on the server by newest or most visited. Each player can have 3 sites with up to 10 pages each.

Share a page with the button at the top and it lands in a chat as a link. Links work everywhere you type: in messages, Blockgram captions and comments, a `name.block` address opens the site in BlockWeb, a normal web address opens in the phone's Browser, and coordinates like `100 64 -200` open Maps with a pin on that spot.

![Sharing a site: Alice sends her page to Bob](media/W1.gif)
![Bob taps the link and the site opens](media/W1b.gif)

---

## For server owners

BlockSocial must be on the server too. Posts, messages and sites are stored in the world (`data/blocksocial.dat`, `blocksocial/images/`, `blocksocial/voice/`).

- `/gamerule blocksocialVoice false`: turns off voice messages.
- `/gamerule blocksocialCalls false`: turns off calls.

Storage stays small: each conversation keeps the sound of its newest 50 voice messages and its newest 30 photos.

## More add-ons

Works with the other [BlockPhone](<link: BlockPhone>) add-ons: [BlockTech](<link: BlockTech>), [Spy Tech](<link: Spy Tech>), [BlockBank](<link: BlockBank>) and [BlockCasino](<link: BlockCasino>). None of them are needed.

## FAQ

**Do I need an account?** No. Your Minecraft name is your profile.

**Can operators see private messages?** Messages are stored in the world file, like everything else in a save. The mod has no screen for reading other people's chats.
