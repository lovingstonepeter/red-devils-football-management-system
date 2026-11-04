package com.example.thymeleaftutorial4.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/playersguidance")
public class PlayerGuidanceController {
    @GetMapping("/index")
    public String indexGuidePlayers(){
        return "players/player_guidance/index";
    }
    @GetMapping("/attacking-midfielder")
    public String attackMidGuidePlayers(){
        return "players/player_guidance/attacking-midfielder";
    }
    @GetMapping("/central-midfielder")
    public String centralMidGuidePlayers(){
        return "players/player_guidance/central-midfielder";
    }
    @GetMapping("/defensive-midfielder")
    public String defensiveMidGuidePlayers(){
        return "players/player_guidance/defensive-midfielder";
    }
    @GetMapping("/fullback")
    public String fullBackGuidePlayers(){
        return "players/player_guidance/fullback";
    }
    @GetMapping("/centre-back")
    public String centreBackGuidePlayers(){
        return "players/player_guidance/centre-back";
    }
    @GetMapping("/goalkeeper")
    public String goalKeeperGuidePlayers(){
        return "players/player_guidance/goalkeeper";
    }
    @GetMapping("/RoleEight")
    public String RoleEightGuidePlayers(){
        return "players/player_guidance/RoleEight";
    }
    @GetMapping("/second-striker")
    public String secondStrikerGuidePlayers(){
        return "players/player_guidance/second-striker";
    }

    @GetMapping("/striker")
    public String strikerGuidePlayers(){
        return "players/player_guidance/striker";
    }
    @GetMapping("/winger")
    public String wingerGuidePlayers(){
        return "players/player_guidance/winger";
    }
}
