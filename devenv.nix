{ pkgs, ... }:

{
  # Gradle comes from the pinned wrapper, not from nixpkgs.
  languages.java = {
    enable = true;
    jdk.package = pkgs.temurin-bin-21;
  };

  # porting/transform.sh builds upstream, which compiles with 21 and runs its Gradle daemon on 25.
  env.JDK21_HOME = pkgs.temurin-bin-21.home;
  env.JDK25_HOME = pkgs.temurin-bin-25.home;
}
