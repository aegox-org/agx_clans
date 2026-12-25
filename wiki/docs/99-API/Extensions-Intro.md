---
sidebar_position: 2
---

# AGX Clans Extensions

AGX Clans offers an extensions capability for developers who want to add functionality to AGX Clans without needing to create a full plugin. 

Creating an extension comes with many advantages, such as automatically-updating configuration files, reload support 
and [languages support](./extensions-mesages.md).

AGX Clans provides an [template extension](https://github.com/booksaw/AGX Clans-Template-Extension) which can act as 
a foundation for extensions. Additionally, AGX Clans has several [Official Extensions](https://github.com/booksaw/AGX Clans/tree/master/extensions) 
which can be used for reference and inspiration.

The AGX Clans wiki also includes an [extension browser](/extensions), information on how to add your extension can be 
found below.

## Setting up your workspace

Configure your maven just like if you were using the API in an external plugin: 
You can either add this plugin as a build path to your project or add it via maven:

```xml

<repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
</repository>
```

```xml

<dependency>
    <groupId>com.github.booksaw</groupId>
    <artifactId>AGX Clans</artifactId>
    <version>VERSION</version>
    <scope>provided</scope>
</dependency>
```

## Create your extensions.yml

Like spigots [plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/), the extension API requires an extension.yml file 
with metadata about the extension. See the possible options below (this is taken from the template extension)
```yaml
# [Mandatory] The unique name of the extension
name: MyFirstExtension

# [Mandatory] The fully qualified path to your main class
main: com.example.AGX Clans.MyFirstExtension

# [Optional] The version of the extension (uses Maven filtering)
version: ${project.version}

# [Optional] The author of the extension
author: ADeveloper

# [Optional] A short description of what the extension does
description: An example extension that demonstrates the AGX Clans API.

# [Optional] The website for the extension (e.g., GitHub link)
website: https://github.com/booksaw/AGX Clans

# [Optional] List of other AGX Clans EXTENSIONS required to run
depend: []

# [Optional] List of other AGX Clans EXTENSIONS that are optional
softdepend: []

# [Optional] List of Bukkit PLUGINS required to run (e.g., Vault, WorldGuard)
plugin-depend: []

# [Optional] List of Bukkit PLUGINS that are optional
plugin-softdepend: []
```

## Main Class

Each Extension must include a class (referenced in extension.yml) which extends [`AGX ClansExtension`](https://AGX Clans.booksaw.dev/apidocs/com/booksaw/AGX Clans/extension/AGX ClansExtension.html). This class is the 
entrypoint of the plugin and is responsible for registering any required events or commands.

The most important methods likely will be the `onEnable` method which is called when the extension is enabled, and `onDisable` 
which is called when the plugin is disabled. These methods are also called when AGX Clans is reloaded to ensure automatic 
consistency with AGX Clans.

```yaml
@Override
public void onEnable() {

}

@Override
public void onDisable() {

}
```

## Adding your extension to the wiki

Once you have created and published an extension, you can add the extension to the [AGX Clans extension browser](/extensions). 
Simply create a PR to add a new Markdown file to the [Wiki Extensions](https://github.com/booksaw/AGX Clans/tree/master/wiki/extensions)
directory. This page includes a Markdown table at the top of the page which is used to populate sidebar with information. 
