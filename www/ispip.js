var exec = require('cordova/exec');

var IsPIP = {
    isPIPActive: function(success, error) {
        exec(function(result) {
            success(result);
        }, error, "IsPIPPlugin", "isPIPActive", []);
    }
};

module.exports = IsPIP;
