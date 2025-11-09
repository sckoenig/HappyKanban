
<h1 align="center">
  <br>
  <a href=""><img src="./webapp/src/assets/smilie_green.svg" alt=":)" width="100"></a>
  <br>
  HappyKanban
  <br>
</h1>

<h4 align="center">A Kanban Board with Live Updates via WebSocket and Mood Documentation for the Team.</h4>


<p align="center">
 <a href="#about">About</a> •
  <a href="#key-features">Key Features</a> •
 <a href="#content">Content</a> •
  <a href="#how-to-use">How To Use</a> •
<a href="#credits">Credits</a> •
</p>

![showcase](./doc/showcase.gif)

## About

This repository contains the code for HappyKanban - a Kanban Board developed as a team project
in the Software Engineering II Course at HAW Hamburg. The application was developed
in three sprints using Scrum. 
For the course, the application was deployed on a VM at HAW, using a Gitlab pipeline, Nginx and a MySQL database.

***Note***: This is a backup after the HAW Gitlab
was lost during the [Hack](https://www.haw-hamburg.de/cyberangriff/),
so some things might be missing and/or not working. The application is no longer online
and not intended for production use at the time.

## Key Features

- Invite Members to your board with different privileges
- Get Live Updates via WebSocket
- Create your own Columns and Cards with Priority and Cost
- Create your own Labels for Tagging and Filtering Cards
- Filter cards by Labels, Keywords or Assignees
- Sort cards by date, title, priority or cost
- Team Members can document their current mood daily
- View average Mood of your Team for a specific range of time

## Content

This repository contains the following:
```` 
root/
├── doc/
├── happykanban/
│   ├── src/
│   └── Dockerfile
├── webapp/
│   ├── src/
│   └── Dockerfile
├── .local.env
└── docker-compose.yml

````

- ```happykanban```: Backend using Java with Spring Boot (including Spring Data JPA & Hibernate, Spring Security and WebSockets)
- ```webapp```: Frontend using Angular and TypeScript

The ```docs``` folder contains project documentation including architecture and design mockups.

## How To Use

To start all Services locally, you can use docker compose with the local environment:

```bash
docker compose -f docker-compose.yml --env-file .local.env up --build
```

You can stop the services with:
```bash
docker compose down
```

## Credits

- Icons are taken from ...
    - The sources of the icons used were lost. If you see your Icon used here, please let me know, so I can credit you.
- Login Screen Picture from  [Angela Roma on Pexels](https://www.pexels.com/photo/stationery-near-board-with-inscription-7319193/)

