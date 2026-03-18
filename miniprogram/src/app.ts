App<IAppOption>({
  globalData: {
    appName: "EightMall",
  },
  onLaunch() {
    console.log("EightMall miniprogram bootstrapped");
  },
});

interface IAppOption {
  globalData: {
    appName: string;
  };
}
