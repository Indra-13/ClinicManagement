package com.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

	@GetMapping("/")
	public String showHome() { return "common_pages/home"; }

	@GetMapping("/login")
	public String showLogin() { return "common_pages/login"; }
}