terraform {
  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 4.7.0"
    }
  }
}

provider "docker" {
  host = "unix:///var/run/docker.sock"
}

data "docker_image" "bustrack" {
  name = "bustrack:1.0"
}

resource "docker_network" "bustrack_network" {
  name = "bustrack-terraform-network"
}

resource "docker_container" "bustrack_demo" {
  name  = "bustrack-terraform-demo"
  image = data.docker_image.bustrack.id

  entrypoint = ["/bin/sh", "-c"]
  command    = ["java -version && sleep infinity"]

  networks_advanced {
    name = docker_network.bustrack_network.name
  }
}

output "container_name" {
  value = docker_container.bustrack_demo.name
}

output "network_name" {
  value = docker_network.bustrack_network.name
}
